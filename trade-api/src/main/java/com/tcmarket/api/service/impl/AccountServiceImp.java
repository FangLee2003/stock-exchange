package com.tcmarket.api.service.impl;

import com.tcmarket.api.common.BaseResponse;

import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.component.RedisData;
import com.tcmarket.api.constants.MessageUnit;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.dto.response.*;
import com.tcmarket.api.entity.*;
import com.tcmarket.api.enums.*;
import com.tcmarket.api.reponsitory.*;
import com.tcmarket.api.service.AccountService;
import com.tcmarket.api.service.RedisService;
import com.tcmarket.api.utils.DateUtils;
import com.tcmarket.api.utils.JwtTokenUtil;
import com.tcmarket.api.utils.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import java.sql.Timestamp;
import java.util.*;

import static com.tcmarket.api.utils.StringUtils.getRandomTransactionName;

@Service
public class AccountServiceImp implements AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountServiceImp.class);
    private final JwtTokenUtil jwtTokenUtil;
    private final UserRepository repository;
    private final GroupRepository groupRepository;
    private final LeverageRepository leverageRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;
    private final AccountTransactionRepository accountTransactionRepository;
    private final BankAccountAdminRepository bankAccountAdminRepository;
    private final CurrencyAdminRepository currencyAdminRepository;
    private final TransactionRequestRepository transactionRequestRepository;
    private final UserProfileRepository userProfileRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionTradeRepository transactionTradeRepository;

    private final RedisService redisService;

    public AccountServiceImp(JwtTokenUtil jwtTokenUtil, UserRepository repository, GroupRepository groupRepository, LeverageRepository leverageRepository, UserRepository userRepository, JdbcTemplate jdbcTemplate, AccountTransactionRepository accountTransactionRepository, BankAccountAdminRepository bankAccountAdminRepository, CurrencyAdminRepository currencyAdminRepository, TransactionRequestRepository transactionRequestRepository, UserProfileRepository userProfileRepository, BankAccountRepository bankAccountRepository, TransactionTradeRepository transactionTradeRepository, RedisService redisService) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.repository = repository;
        this.groupRepository = groupRepository;
        this.leverageRepository = leverageRepository;
        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.accountTransactionRepository = accountTransactionRepository;
        this.bankAccountAdminRepository = bankAccountAdminRepository;
        this.currencyAdminRepository = currencyAdminRepository;
        this.transactionRequestRepository = transactionRequestRepository;
        this.userProfileRepository = userProfileRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.transactionTradeRepository = transactionTradeRepository;
        this.redisService = redisService;
    }


    @Override
    public BaseResponse<?> addAccountTransaction(AccountTransactionRequest request, HttpServletRequest requestHeader) {

        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [addAccountTransaction] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [addAccountTransaction] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            // Check group ton tai trong db khong
            Optional<Group> groupOptional = groupRepository.findById(UUID.fromString(request.getGroupId()));
            if (!groupOptional.isPresent()) {
                log.error("[ERROR] [AccountServiceImp] [addAccountTransaction] " + request.getGroupId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getGroupId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getGroupId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
            }
            UUID transactionId = UUID.randomUUID();
            String transactionNumber = getRandomTransactionName();
            AccountTransaction accountTransaction = new AccountTransaction();
            accountTransaction.setId(transactionId);
            accountTransaction.setUser(isCheckUserExits);
            accountTransaction.setTransactionAccount(transactionNumber);
            accountTransaction.setGroup(groupOptional.get());
            accountTransaction.setCurrency(AccountTransactionEnum.USD);
            accountTransaction.setBalance(Double.valueOf(groupOptional.get().getInitialDeposit()));
            accountTransaction.setLeverageCode(MessageUnit.LEVERAGE_CODE_DEFAULT);
            accountTransaction.setRequestMaster(RequestMasterEnum.INIT);
            accountTransaction.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            accountTransaction.setEquity(0.0);
            accountTransaction.setMargin(0.0);
            accountTransaction.setCredit(0.0);
            accountTransaction.setForWithdrawal(0.0);
            if (Double.parseDouble(groupOptional.get().getInitialDeposit()) > 0.0) {
                Double amount = Double.parseDouble(groupOptional.get().getInitialDeposit());
                log.info("[INFO] [AccountServiceImp] [addAccountTransaction]: deposit in account transaction : " + transactionNumber);
                String result = insertTransactionHistory(transactionId, amount, (double) 0, amount, request.getExchangeRate(), AccountTransactionEnum.USD.getType(), TransactionHistoryEnum.DEPOSIT.getType(), null);
                if (MessageUnit.TRANSACTION_HISTORY_SUCCESS.equalsIgnoreCase(result)) {
                    accountTransactionRepository.save(accountTransaction);
                } else {
                    return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
                }
            } else {
                accountTransactionRepository.save(accountTransaction);
            }
            //Thay đổi số dư lên Redis ( lưu real time)
            TotalBalance totalBalance = new TotalBalance();
            totalBalance.setBalance(accountTransaction.getBalance());
            totalBalance.setEquity(accountTransaction.getBalance());
            totalBalance.setCredit(0.0);
            totalBalance.setMargin(0.0);
            totalBalance.setFreeFunds(0.0);
            totalBalance.setMarginLevel(0.0);
            totalBalance.setProfit(0.0);
            // totalBalance.setVolume(0.0);
            log.info("[INFO] [AccountServiceImp] [addAccountTransaction]: Khởi tạo tài khoản ví lên redis: " + totalBalance.toString());
            redisService.setValue(MessageUnit.TOTAL_BALANCE_REDIS + ":" + String.valueOf(transactionId), totalBalance.toString());

            return new BaseResponse<>().success(accountTransaction);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [addAccountTransaction]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    @Override
    public BaseResponse<?> changeLeverage(AccountTransactionRequest request) {
        //
        Optional<AccountTransaction> optionalAccountTransaction = accountTransactionRepository.findById(UUID.fromString(request.getTransTranId()));
        if (!optionalAccountTransaction.isPresent()) {
            log.error("[ERROR] [AccountServiceImp] [changeLeverage] " + request.getTransTranId() + " : " + MessageUnit.NOT_FOUND_ACCT_TRAN_ID);
            return new BaseResponse<>().error(MessageUnit.NOT_FOUND_LEVERAGE_ID, request.getGroupId() + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID, request.getTransTranId() + " : " + MessageUnit.MESSAGE_EN_NOT_FOUND_ACCT_TRAN_ID, null);
        }
        Leverage leverageExits = leverageRepository.getLeverByCode(request.getLeverageCode());
        if (Objects.isNull(leverageExits)) {
            log.error("[ERROR] [AccountServiceImp] [changeLeverage] " + request.getLeverageCode() + " : " + MessageUnit.NOT_FOUND_LEVERAGE_ID);
            return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getLeverageCode() + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_LEVERAGE_ID, request.getLeverageCode() + " : " + MessageUnit.MESSAGE_EN_NOT_FOUND_LEVERAGE_ID, null);
        }

        try {
            AccountTransaction accountTransactionUpdate = optionalAccountTransaction.get();
            accountTransactionUpdate.setLeverageCode(request.getLeverageCode());
            accountTransactionUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            accountTransactionRepository.saveAndFlush(accountTransactionUpdate);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [changeLeverage]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<DepositGenQRCodeBankResponse> genQRCodeDeposit(String amount) {

        try {
            //Lay tai khoan bank primary bank
            List<BankAccountAdmin> bankAccountAdmin = bankAccountAdminRepository.getBankAccountAdminByType(BankAccountAdminEnum.BANK);
            //Lay exchangeRate tu admin
            CurrencyAdmin currencyAdmin = currencyAdminRepository.getCurrencyAdminIdByType(AccountTransactionEnum.USD.getType());
            if (!bankAccountAdmin.isEmpty() && Objects.nonNull(currencyAdmin)) {
                String transactionCode = StringUtils.getRandomTransactionName() + System.currentTimeMillis();
                int random_int = (int) (Math.random() * (bankAccountAdmin.size() - 1));
                BankAccountAdmin bankAccountAdmin1 = bankAccountAdmin.get(random_int);
                //send to VietOr code
                GenQrRequest genQrRequest = new GenQrRequest();
                genQrRequest.setAccountNo(bankAccountAdmin1.getAccountNumber());
                genQrRequest.setAccountName(bankAccountAdmin1.getBankName());
                genQrRequest.setAcqId(bankAccountAdmin1.getBin());
                genQrRequest.setAmount(String.valueOf(Integer.parseInt(amount) * Integer.parseInt(currencyAdmin.getAmount())));
                genQrRequest.setAddInfo(transactionCode);
                genQrRequest.setFormat(MessageUnit.GEN_QR_FORMAT);
                genQrRequest.setTemplate(MessageUnit.GEN_QR_TEMPLATE);
                GenQrResponse genQrResponse = genQrCode(genQrRequest);
                if (Objects.isNull(genQrResponse)) {
                    log.error("[ERROR] [AccountServiceImp] [genQRCodeDeposit]: loi khong gen duoc qr ");
                    return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
                }
                //  String qrCodeUrlNew = String.format(qrCodeUrl, bankAccountAdmin.getBankName(), bankAccountAdmin.getAccountNumber(), String.valueOf(Integer.valueOf(amount) * Integer.valueOf(currencyAdmin.getAmount())), bankAccountAdmin.getBankAccount(), transactionCode);
                log.info("[INFO] [AccountServiceImp] [genQRCodeDeposit]: " + genQrResponse.getData().getQrCode());
                DepositGenQRCodeBankResponse response = new DepositGenQRCodeBankResponse();
                response.setAmount(amount);
                response.setBankName(bankAccountAdmin1.getBankName());
                response.setAccountName(bankAccountAdmin1.getBankAccount());
                response.setExchangeRate(currencyAdmin.getAmount());
                response.setTransactionCode(transactionCode);
                response.setQrCode(genQrResponse.getData().getQrCode());
                response.setAccountNumber(bankAccountAdmin1.getAccountNumber());
                return new BaseResponse<>().success(response);
            } else {
                log.error("[ERROR] [AccountServiceImp] [genQRCodeDeposit]: khong co tai khoan Bank Account Admin ");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [genQRCodeDeposit]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<?> depositAccountTransaction(HttpServletRequest httpServletRequest, DepositAccountTransactionRequest request) {
        boolean isCheckTransactionCode = false;
        // Validate imageTransfer có trùng với transactionCode không ?
        if (!request.getQrCode().contains(request.getTransactionCode())) {
            log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction]: imageTransfer không trùng với transactionCode ");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

        //Validate transactionCode có bị trùng không ??
        String sql = "SELECT is_check_transaction_code('" + request.getTransactionCode() + "')";
        isCheckTransactionCode = jdbcTemplate.queryForObject(sql, Boolean.class);
        if (isCheckTransactionCode) {
            log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction]: Transaction code đã tồn tại! ");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

        //checkToken đã hết hạn chưa?
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(request.getTransId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            if (GroupEnum.DEMO.equals(isCheckAccountTran.getGroup().getType())) {
                log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction] " + " : " + "Tài khoản demo không được nạp tiền");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Luu lai lich su giao dịch
            TransactionRequest transactionRequest = new TransactionRequest();
            transactionRequest.setTransactionCode(request.getTransactionCode());
            transactionRequest.setTransId(request.getTransId());
            transactionRequest.setAmount(request.getAmount());
            transactionRequest.setExchangeRate(request.getExchangeRate());
            transactionRequest.setExchangeAmount(request.getAmount() * request.getExchangeRate());
            transactionRequest.setImageTransfer(request.getImageTransfer());
            transactionRequest.setTransactionType(TransactionHistoryEnum.DEPOSIT);
            transactionRequest.setStatus(TransactionRequestEnum.PENDING);
            if (BankAccountEnum.BANK.getType().equals(request.getType().toUpperCase())) {
                transactionRequest.setType(BankAccountEnum.BANK);
            } else if (BankAccountEnum.USDT.getType().equals(request.getType().toUpperCase())) {
                transactionRequest.setType(BankAccountEnum.USDT);
            } else {
                log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction]: " + "type is only BANK/USDT ");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            transactionRequest.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            transactionRequestRepository.save(transactionRequest);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [depositAccountTransaction]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<UsdtAccountAminResponse> getUsdtAccountAdmin() {
        List<BankAccountAdmin> usdtAccount = bankAccountAdminRepository.getBankAccountAdminByType(BankAccountAdminEnum.USDT);
        if (Objects.nonNull(usdtAccount)) {
            UsdtAccountAminResponse response = new UsdtAccountAminResponse();
            String transactionCode = StringUtils.getRandomTransactionName() + System.currentTimeMillis();
            response.setDigitalCurrency(usdtAccount.get(0).getDigitalCurrency());
            response.setQrCodeDigitalCurrency(usdtAccount.get(0).getQrCodeDigitalCurrency());
            response.setTransactionCode(transactionCode);
            return new BaseResponse<>().success(response);
        } else {
            log.error("[ERROR] [AccountServiceImp] [getUserAccountAdmin]: khong co tai khoan USDT Admin ");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    @Transactional(rollbackOn = {Exception.class})
    public BaseResponse<?> transferAccountTransaction(HttpServletRequest httpServletRequest, TransferAccountTransactionRequest request) {
        //Kiem tra so du >0
        if (request.getAmount() <= 0.0) {
            log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction] " + " : " + MessageUnit.MESSAGE_VI_ZERO_THAN_GREATER_BALANCE_ACCOUNT_TRANSACTION);
            return new BaseResponse<>().error(MessageUnit.ZERO_THAN_GREATER_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_VI_ZERO_THAN_GREATER_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_EN_ZERO_THAN_GREATER_BALANCE_ACCOUNT_TRANSACTION, null);
        }
        //checkToken đã hết hạn chưa?
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            //Kiểm tra Account đã xác thực ekyc chưa ??
//            UserProfile isCheckUserEKYC = userProfileRepository.getUserProfile(isCheckUserExits.getId(), UserProfilEnum.APPROVE);
//            if (Objects.isNull(isCheckUserEKYC)) {
//                log.error("[ERROR] [AccountServiceImp] [getWithdrawBankAccount] " + email + " : " + MessageUnit.MESSAGE_VI_IDENTIFY_EKYC_ACCOUNT);
//                return new BaseResponse<>().error(MessageUnit.IDENTIFY_EKYC_ACCOUNT, email + " : " + MessageUnit.MESSAGE_VI_IDENTIFY_EKYC_ACCOUNT, email + " : " + MessageUnit.MESSAGE_EN_IDENTIFY_EKYC_ACCOUNT, null);
//            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTranDebit = accountTransactionRepository.isCheckAccountExits(request.getTransIdDebit(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTranDebit)) {
                log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction] " + "Tài khoản chuyển tiền" + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            AccountTransaction isCheckAccountTranCredit = accountTransactionRepository.isCheckAccountExits(request.getTransIdCredit(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTranCredit)) {
                log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction] " + "Tài khoản nhận tiền" + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Kiểm tra tài khoản thuộc group demo hay không
            if (GroupEnum.DEMO.equals(isCheckAccountTranDebit.getGroup().getType()) || GroupEnum.DEMO.equals(isCheckAccountTranCredit.getGroup().getType())) {
                log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction] " + "Tài khoản demo" + " : " + "không được chuyển tiền cho nhau");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Kiểm tra Tài khoản chuyển tiền có đủ tiền không?
            if (isCheckAccountTranDebit.getBalance() < request.getAmount()) {
                log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction] " + " : " + MessageUnit.MESSAGE_VI_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION);
                return new BaseResponse<>().error(MessageUnit.NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_VI_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_EN_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, null);

            }
            //Luu lai bien dong so du
            log.info("[INFO] [AccountServiceImp] [transferAccountTransaction] [afterAcctTranDebit]: " + "Trừ tiền từ tài khoản chuyển tiền");
            Double beforeAcctTranDebit = isCheckAccountTranDebit.getBalance();
            Double afterAcctTranDebit = isCheckAccountTranDebit.getBalance() - request.getAmount();
            isCheckAccountTranDebit.setBalance(afterAcctTranDebit);
            isCheckAccountTranDebit.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            log.info("[INFO] [AccountServiceImp] [transferAccountTransaction] [afterAcctTranDebit]: " + "Lưu biến động số dư tài khoản chuyển tiền");
            insertTransactionHistory(isCheckAccountTranDebit.getId(), request.getAmount(), beforeAcctTranDebit, afterAcctTranDebit, request.getExchangeRate(), request.getCurrency(), TransactionHistoryEnum.INTERNAL.getType(), "Trừ tiền từ tài khoản chuyển tiền : " + isCheckAccountTranDebit.getTransactionAccount());
            accountTransactionRepository.save(isCheckAccountTranDebit);


            log.info("[INFO] [AccountServiceImp] [transferAccountTransaction] [afterAcctTranCredit]: " + "Cộng tiền cho tài khoản nhận tiền");
            Double beforeAcctTranCredit = isCheckAccountTranCredit.getBalance();
            Double afterAcctTranCredit = isCheckAccountTranCredit.getBalance() + request.getAmount();
            isCheckAccountTranCredit.setBalance(afterAcctTranCredit);
            isCheckAccountTranCredit.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            log.info("[INFO] [AccountServiceImp] [transferAccountTransaction] [afterAcctTranCredit]: " + "Lưu biến động số dư tài khoản nhận tiền");
            insertTransactionHistory(isCheckAccountTranCredit.getId(), request.getAmount(), beforeAcctTranCredit, afterAcctTranCredit, request.getExchangeRate(), request.getCurrency(), TransactionHistoryEnum.INTERNAL.getType(), "Cộng tiền cho tài khoản nhận tiền" + isCheckAccountTranCredit.getTransactionAccount());
            accountTransactionRepository.save(isCheckAccountTranCredit);

            //Cập nhật lại thông tin số dư trên Redis
            RedisData redisDataDebit = new RedisData(redisService, MessageUnit.TOTAL_BALANCE_REDIS +":"+isCheckAccountTranDebit.getId().toString(), afterAcctTranDebit);
            redisDataDebit.start();

            RedisData redisDataCredit = new RedisData(redisService,MessageUnit.TOTAL_BALANCE_REDIS +":"+ isCheckAccountTranCredit.getId().toString(), afterAcctTranCredit);
            redisDataCredit.start();

            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [transferAccountTransaction]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<WithdrawBankAccountResponse> getWithdrawBankAccount(HttpServletRequest httpServletRequest, String typeBankAccount) {
        //checkToken đã hết hạn chưa?
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getWithdrawBankAccount] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [getWithdrawBankAccount] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            //Kiểm tra Account đã xác thực ekyc chưa ??
            UserProfile isCheckUserEKYC = userProfileRepository.getUserProfile(isCheckUserExits.getId(), UserProfilEnum.APPROVE);
            if (Objects.isNull(isCheckUserEKYC)) {
                log.error("[ERROR] [AccountServiceImp] [getWithdrawBankAccount] " + email + " : " + MessageUnit.MESSAGE_VI_IDENTIFY_EKYC_ACCOUNT);
                return new BaseResponse<>().error(MessageUnit.IDENTIFY_EKYC_ACCOUNT, email + " : " + MessageUnit.MESSAGE_VI_IDENTIFY_EKYC_ACCOUNT, email + " : " + MessageUnit.MESSAGE_EN_IDENTIFY_EKYC_ACCOUNT, null);
            }
            WithdrawBankAccountResponse responses = new WithdrawBankAccountResponse();
            String transactionCode = StringUtils.getRandomTransactionName() + System.currentTimeMillis();
            responses.setTransactionCode(transactionCode);
            if (BankAccountEnum.BANK.getType().equals(typeBankAccount.toUpperCase())) {
                List<BankAccount> listBankAccount = bankAccountRepository.getBankAccountByType(isCheckUserExits.getId(), BankAccountEnum.BANK);
                responses.setListBankAccounts(listBankAccount);
                return new BaseResponse<>().success(responses);
            }
            if (BankAccountEnum.USDT.getType().equals(typeBankAccount.toUpperCase())) {
                List<BankAccount> listBankAccount = bankAccountRepository.getBankAccountByType(isCheckUserExits.getId(), BankAccountEnum.USDT);
                responses.setListBankAccounts(listBankAccount);
                return new BaseResponse<>().success(responses);
            }
            return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);

        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getWithdrawBankAccount]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    @Transactional(rollbackOn = {Exception.class})
    public BaseResponse<?> withdrawAccountTransaction(HttpServletRequest httpServletRequest, WithdrawAccountTransactionRequest request) {
        boolean isCheckTransactionCode = false;

        //Validate transactionCode có bị trùng không ??
        String sql = "SELECT is_check_transaction_code('" + request.getTransactionCode() + "')";
        isCheckTransactionCode = jdbcTemplate.queryForObject(sql, Boolean.class);
        if (isCheckTransactionCode) {
            log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction]: Transaction code đã tồn tại! ");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

        //checkToken đã hết hạn chưa?
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(request.getTransId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Kiểm tra tài khoản thuộc group demo hay không
            if (GroupEnum.DEMO.equals(isCheckAccountTran.getGroup().getType())) {
                log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction] " + "Tài khoản demo" + " : " + "không được chuyển tiền cho nhau");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Check bankAccountId thuoc userID nay khong?
            BankAccount isCheckBankAccount = bankAccountRepository.isCheckBankAccount(request.getBankAccountId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckBankAccount)) {
                log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUNT_BANK_ACCOUNT);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            //Kiểm tra Tài khoản chuyển tiền có đủ tiền không?
            if (isCheckAccountTran.getBalance() < request.getAmount()) {
                log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction] " + " : " + MessageUnit.MESSAGE_VI_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION);
                return new BaseResponse<>().error(MessageUnit.NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_VI_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_EN_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, null);

            }
            Double beforeAcctTranWithdraw = isCheckAccountTran.getBalance();
            Double afterAcctTranWithdraw = isCheckAccountTran.getBalance() - request.getAmount();
            isCheckAccountTran.setBalance(afterAcctTranWithdraw);
            accountTransactionRepository.save(isCheckAccountTran);
            log.info("[INFO] [AccountServiceImp] [transferAccountTransaction] [withdrawAccountTransaction]: " + "Lưu biến động số dư tài khoản rút tiền");
            insertTransactionHistory(isCheckAccountTran.getId(), request.getAmount(), beforeAcctTranWithdraw, afterAcctTranWithdraw, request.getExchangeRate(), request.getCurrency(), TransactionHistoryEnum.WITHDRAW.getType(), null);
            //Luu lai lich su giao dịch
            TransactionRequest transactionRequest = new TransactionRequest();
            transactionRequest.setTransactionCode(request.getTransactionCode());
            transactionRequest.setTransId(request.getTransId());
            transactionRequest.setAmount(request.getAmount());
            transactionRequest.setExchangeRate(request.getExchangeRate());
            transactionRequest.setExchangeAmount(request.getAmount() * request.getExchangeRate());
            transactionRequest.setBankAccountId(isCheckBankAccount.getId());
            transactionRequest.setTransactionType(TransactionHistoryEnum.WITHDRAW);
            transactionRequest.setStatus(TransactionRequestEnum.PENDING);
            transactionRequest.setType(isCheckBankAccount.getTypeBankAccount());
            transactionRequest.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            transactionRequestRepository.save(transactionRequest);
            //Cập nhật lại thông tin số dư trên Redis

            RedisData redisDataWithdraw = new RedisData(redisService,MessageUnit.TOTAL_BALANCE_REDIS +":"+ isCheckAccountTran.getId().toString(), afterAcctTranWithdraw);
            redisDataWithdraw.start();


            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [withdrawAccountTransaction]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    //Lấy tất cả những lệnh rút tiền, nạph tiền
    @Override
    public BaseResponse<PageResponse> getListPaymentHistory(HttpServletRequest httpServletRequest, PaymentHistoryRequest request) {
        //checkToken đã hết hạn chưa?
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getListPaymentHistory] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [getListPaymentHistory] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(request.getTransId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [getListPaymentHistory] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(transactionRequestRepository.getTotalLastPayment(request.getTransId()));
            pageResponse.setSize(request.getSize());
            pageResponse.setPage(request.getPage());

            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            List<TransactionRequest> listPaymentHistory = transactionRequestRepository.getLastPayment(request.getTransId(), pageable);
            if (listPaymentHistory.isEmpty()) {
                log.error("[ERROR] [AccountServiceImp] [getListPaymentHistory]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            List<PaymentHistoryResponse> responses = new ArrayList<>();
            listPaymentHistory.stream().forEach(m -> {
                PaymentHistoryResponse paymentHistoryResponse = new PaymentHistoryResponse();
                paymentHistoryResponse.setId(m.getTransactionCode());
                paymentHistoryResponse.setPaymentType(m.getType().getType());
                paymentHistoryResponse.setStatus(m.getStatus().getStatus());
                paymentHistoryResponse.setType(m.getTransactionType().getType());
                paymentHistoryResponse.setDate(DateUtils.convertTimestampToDate(m.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (TransactionHistoryEnum.DEPOSIT.equals(m.getTransactionType())) {
                    paymentHistoryResponse.setAmount("+" + String.valueOf(m.getAmount()));
                } else if (TransactionHistoryEnum.WITHDRAW.equals(m.getTransactionType())) {
                    paymentHistoryResponse.setAmount("-" + String.valueOf(m.getAmount()));
                }
                responses.add(paymentHistoryResponse);

            });
            pageResponse.setList(responses);
            return new BaseResponse<>().success(pageResponse);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getListPaymentHistory]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    //Lấy tất cả những lệnh rút tiền, nạp tiền thành công
    @Override
    public BaseResponse<?> getListLedgers(HttpServletRequest httpServletRequest, PaymentHistoryRequest request) {
        //checkToken đã hết hạn chưa?
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getListLedgers] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [getListLedgers] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(request.getTransId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [getListLedgers] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(transactionRequestRepository.getTotalListLedgers(request.getTransId()));
            pageResponse.setSize(request.getSize());
            pageResponse.setPage(request.getPage());

            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            List<TransactionRequest> listPaymentHistory = transactionRequestRepository.getListLedgers(request.getTransId(), pageable);
            if (listPaymentHistory.isEmpty()) {
                log.error("[ERROR] [AccountServiceImp] [getListLedgers]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            List<PaymentHistoryResponse> responses = new ArrayList<>();
            listPaymentHistory.stream().forEach(m -> {
                PaymentHistoryResponse paymentHistoryResponse = new PaymentHistoryResponse();
                paymentHistoryResponse.setId(m.getTransactionCode());
                paymentHistoryResponse.setPaymentType(m.getType().getType());
                paymentHistoryResponse.setStatus(m.getStatus().getStatus());
                paymentHistoryResponse.setType(m.getTransactionType().getType());
                paymentHistoryResponse.setDate(DateUtils.convertTimestampToDate(m.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (TransactionHistoryEnum.DEPOSIT.equals(m.getTransactionType())) {
                    paymentHistoryResponse.setAmount("+" + String.valueOf(m.getAmount()));
                } else if (TransactionHistoryEnum.WITHDRAW.equals(m.getTransactionType())) {
                    paymentHistoryResponse.setAmount("-" + String.valueOf(m.getAmount()));
                }
                responses.add(paymentHistoryResponse);

            });
            pageResponse.setList(responses);

            return new BaseResponse<>().success(pageResponse);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getListLedgers]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    public String insertTransactionHistory(UUID transId, Double amount, Double beforeAmount, Double afterAmount, Double exchangeRate, String currency, String transType, String note) {
        //su call trigger
        String result = null;
        try {
            log.info("[INFO] [AccountServiceImp] [insertTransactionHistory]: call sequence nextval('get_ft_transaction_history')");
            String sequenceFTSql = "SELECT nextval('get_ft_transaction_history')";
            String FT = "FT" + String.valueOf(jdbcTemplate.queryForObject(sequenceFTSql, Object.class));
            log.info("[INFO] [AccountServiceImp] [insertTransactionHistory]:  " + FT);

            String sql = "SELECT p_insert_transaction_history(?,?,?,?,?,?,?,?,?)";
            log.info("[INFO] [AccountServiceImp] [insertTransactionHistory]: call trigger p_insert_transaction_history");
            log.info("[INFO] [AccountServiceImp] [insertTransactionHistory]: insert data :" + String.format("SELECT p_insert_transaction_history(%s,%s,%s,%s,%s,%s,%s,%s,%s)", transId.toString(), FT, String.valueOf(amount), String.valueOf(beforeAmount), String.valueOf(afterAmount), String.valueOf(exchangeRate), currency, transType, note));

            result = String.valueOf(jdbcTemplate.queryForObject(sql, new Object[]{transId, FT, amount, beforeAmount, afterAmount, exchangeRate, currency, transType, note}, Object.class));
            log.info("[INFO] [AccountServiceImp] [insertTransactionHistory]: result = " + result);
            return result;
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [insertTransactionHistory]: " + e.getMessage());
            return "99";
        }
    }

    @Override
    public BaseResponse<PageResponse> getAllGroup(Integer page, Integer size) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(groupRepository.countListGroup());
            pageResponse.setSize(size);
            pageResponse.setPage(page);

            Pageable pageable = PageRequest.of(page, size);
            LinkedList<Group> listGroupSymbols = groupRepository.getAllListGroup(pageable);

            if (!listGroupSymbols.isEmpty()) {
                pageResponse.setList(listGroupSymbols);
                log.info("[INFO] [AccountServiceImp] [getListGroup] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AccountServiceImp] [getListGroup]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getListGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListTradePosition(TransactionTradeRequest request, HttpServletRequest httpServletRequest) {
        //checkToken đã hết hạn chưa?
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getListTradePosition] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AccountServiceImp] [getListTradePosition] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(request.getTransId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [getListTradePosition] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            PageResponse pageResponse = new PageResponse();
            pageResponse.setSize(request.getSize());
            pageResponse.setPage(request.getPage());
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            List<TransactionTrade> transactionTradeList = new ArrayList<>();
            int count = 0;
            if (MessageUnit.TYPE_OPEN_TRADE.equals(request.getType().toUpperCase())) {
                transactionTradeList = transactionTradeRepository.getOpenPosition(request.getTransId(), pageable);
                count = transactionTradeRepository.countGetOpenPosition(request.getTransId());
            }
            if (MessageUnit.TYPE_ACTIVE_TRADE.equals(request.getType().toUpperCase())) {
                transactionTradeList = transactionTradeRepository.getActivePosition(request.getTransId(), pageable);
                count = transactionTradeRepository.countGetActivePosition(request.getTransId());
            }
            if (MessageUnit.TYPE_CLOSE_TRADE.equals(request.getType().toUpperCase())) {
                transactionTradeList = transactionTradeRepository.getCloseTrade(request.getTransId(), pageable);
                count = transactionTradeRepository.countGetCloseTrade(request.getTransId());
            }
            pageResponse.setTotal(count);
            if (!transactionTradeList.isEmpty()) {
                List<TransactionTradeResponse> transactionTradeResponses = new ArrayList<>();
                for (TransactionTrade transactionTrade : transactionTradeList) {
                    TransactionTradeResponse transactionTradeResponse = new TransactionTradeResponse();
                    transactionTradeResponse.setId(transactionTrade.getId());
                    transactionTradeResponse.setTransAcctId(transactionTrade.getTransId());
                    transactionTradeResponse.setSymbol(transactionTrade.getSymbol());
                    transactionTradeResponse.setVolume(transactionTrade.getVolume());
                    transactionTradeResponse.setSide(transactionTrade.getSide().side);
                    transactionTradeResponse.setOpenPrice(transactionTrade.getOpenPrice());
                    transactionTradeResponse.setCurrentPrice(transactionTrade.getCurrentPrice());
                    transactionTradeResponse.setStopLoss(transactionTrade.getStopLoss());
                    transactionTradeResponse.setTakeProfit(transactionTrade.getTakeProfit());
                    transactionTradeResponse.setSwap(transactionTrade.getSwap());
                    transactionTradeResponse.setCommission(transactionTrade.getCommission());
                    transactionTradeResponse.setProfit(transactionTrade.getProfit());
                    transactionTradeResponse.setActivationPrice(transactionTrade.getActivationPrice());
                    transactionTradeResponse.setOpenTime(transactionTrade.getOpenTime());
                    transactionTradeResponse.setCloseTime(transactionTrade.getCloseTime());
//                    if (transactionTrade.getOpenTime() != null) {
//                        transactionTradeResponse.setOpenTime(DateUtils.convertTimestampToDate(transactionTrade.getOpenTime(), MessageUnit.FORMAT_DATE));
//                    }
//                    if (transactionTrade.getCloseTime() != null) {
//                        transactionTradeResponse.setCloseTime(DateUtils.convertTimestampToDate(transactionTrade.getCloseTime(), MessageUnit.FORMAT_DATE));
//                    }
                    if (transactionTrade.getSideBefore() != null) {
                        transactionTradeResponse.setSideBefore(transactionTrade.getSideBefore());
                    }
                    transactionTradeResponse.setReason(transactionTrade.getReason());
                    if (transactionTrade.getCreatedDate() != null) {
                        transactionTradeResponse.setCreatedDate(DateUtils.convertTimestampToDate(transactionTrade.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    if (transactionTrade.getUpdatedDate() != null) {
                        transactionTradeResponse.setUpdatedDate(DateUtils.convertTimestampToDate(transactionTrade.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    transactionTradeResponses.add(transactionTradeResponse);
                }
                pageResponse.setList(transactionTradeResponses);
                log.info("[INFO] [AccountServiceImp] [getListTradePosition] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AccountServiceImp] [getListTradePosition]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [getListTradePosition]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> createDepositByAdmin(DepositAccountTransactionRequest request, HttpServletRequest requestHeader) {
        String transactionCode = StringUtils.getRandomTransactionName() + System.currentTimeMillis();
        boolean isCheckTransactionCode = false;
        //Validate transactionCode có bị trùng không ??
        String sql = "SELECT is_check_transaction_code('" + transactionCode + "')";
        isCheckTransactionCode = jdbcTemplate.queryForObject(sql, Boolean.class);
        if (isCheckTransactionCode) {
            log.error("[ERROR] [AccountServiceImp] [createDepositByAdmin]: Transaction code đã tồn tại! ");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

        try {
            // Check tai khoan giao dich
            AccountTransaction isCheckAccountTran = accountTransactionRepository.getAccountTransaction(request.getTransId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [createDepositByAdmin] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            if (GroupEnum.DEMO.equals(isCheckAccountTran.getGroup().getType())) {
                log.error("[ERROR] [AccountServiceImp] [createDepositByAdmin] " + " : " + "Tài khoản demo không được nạp tiền");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Luu lai lich su giao dịch
            CurrencyAdmin currencyAdmin = currencyAdminRepository.getAmountCurrencyAdmin();
            Double exchangeRate;
            if (Objects.nonNull(currencyAdmin)) {
                exchangeRate = Double.parseDouble(currencyAdmin.getAmount());
            } else {
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            TransactionRequest transactionRequest = new TransactionRequest();
            transactionRequest.setTransactionCode(transactionCode);
            transactionRequest.setTransId(request.getTransId());
            transactionRequest.setAmount(request.getAmount());
            transactionRequest.setExchangeRate(exchangeRate);
            transactionRequest.setExchangeAmount(request.getAmount() * exchangeRate);
            transactionRequest.setTransactionType(TransactionHistoryEnum.DEPOSIT);
            transactionRequest.setStatus(TransactionRequestEnum.PENDING);
            transactionRequest.setType(BankAccountEnum.ADMIN);
            transactionRequest.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            transactionRequestRepository.save(transactionRequest);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [createDepositByAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> createWithdrawalByAdmin(WithdrawAccountTransactionRequest request, HttpServletRequest requestHeader) {
        String transactionCode = StringUtils.getRandomTransactionName() + System.currentTimeMillis();
        boolean isCheckTransactionCode = false;
        //Validate transactionCode có bị trùng không ??
        String sql = "SELECT is_check_transaction_code('" + transactionCode + "')";
        isCheckTransactionCode = jdbcTemplate.queryForObject(sql, Boolean.class);
        if (isCheckTransactionCode) {
            log.error("[ERROR] [AccountServiceImp] [createWithdrawalByAdmin]: Transaction code đã tồn tại! ");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

        try {
            // Check tai khoan giao dich
            AccountTransaction isCheckAccountTran = accountTransactionRepository.getAccountTransaction(request.getTransId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [createWithdrawalByAdmin] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            // Check bank_account_id
            BankAccount isCheckBankAccount = bankAccountRepository.isCheckBankAccount(request.getBankAccountId(), isCheckAccountTran.getUser().getId());
            if (Objects.isNull(isCheckBankAccount)) {
                log.error("[ERROR] [AccountServiceImp] [createWithdrawalByAdmin] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUNT_BANK_ACCOUNT);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            if (GroupEnum.DEMO.equals(isCheckAccountTran.getGroup().getType())) {
                log.error("[ERROR] [AccountServiceImp] [createWithdrawalByAdmin] " + " : " + "Tài khoản demo không được nạp tiền");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Kiểm tra Tài khoản chuyển tiền có đủ tiền không?
            if (isCheckAccountTran.getBalance() < request.getAmount()) {
                log.error("[ERROR] [AccountServiceImp] [createWithdrawalByAdmin] " + " : " + MessageUnit.MESSAGE_VI_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION);
                return new BaseResponse<>().error(MessageUnit.NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_VI_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, MessageUnit.MESSAGE_EN_NO_ENOUGH_BALANCE_ACCOUNT_TRANSACTION, null);

            }
            Double beforeAcctTranWithdraw = isCheckAccountTran.getBalance();
            Double afterAcctTranWithdraw = isCheckAccountTran.getBalance() - request.getAmount();
            isCheckAccountTran.setBalance(afterAcctTranWithdraw);
            accountTransactionRepository.save(isCheckAccountTran);

            CurrencyAdmin currencyAdmin = currencyAdminRepository.getAmountCurrencyAdmin();
            Double exchangeRate;
            if (Objects.nonNull(currencyAdmin)) {
                exchangeRate = Double.parseDouble(currencyAdmin.getAmount());
            } else {
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            log.info("[INFO] [AccountServiceImp] [transferAccountTransaction] [createWithdrawalByAdmin]: " + "Lưu biến động số dư tài khoản rút tiền");
            insertTransactionHistory(isCheckAccountTran.getId(), request.getAmount(), beforeAcctTranWithdraw, afterAcctTranWithdraw, exchangeRate, request.getCurrency(), TransactionHistoryEnum.WITHDRAW.getType(), null);

            //Luu lai lich su giao dịch
            TransactionRequest transactionRequest = new TransactionRequest();
            transactionRequest.setTransactionCode(transactionCode);
            transactionRequest.setTransId(request.getTransId());
            transactionRequest.setAmount(request.getAmount());
            transactionRequest.setExchangeRate(exchangeRate);
            transactionRequest.setExchangeAmount(request.getAmount() * exchangeRate);
            transactionRequest.setBankAccountId(isCheckBankAccount.getId());
            transactionRequest.setTransactionType(TransactionHistoryEnum.WITHDRAW);
            transactionRequest.setStatus(TransactionRequestEnum.PENDING);
            transactionRequest.setType(BankAccountEnum.ADMIN);
            transactionRequest.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            transactionRequestRepository.save(transactionRequest);
            //Cập nhật lại thông tin số dư trên Redis

            RedisData redisDataWithdraw = new RedisData(redisService, MessageUnit.TOTAL_BALANCE_REDIS +":"+ isCheckAccountTran.getId().toString(), afterAcctTranWithdraw);
            redisDataWithdraw.start();


            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [createWithdrawalByAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    private GenQrResponse genQrCode(GenQrRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-client-id", "69156325-436c-45b0-8d1a-c4625090902b");
        headers.set("x-api-key", "82543f5a-91ef-486c-a5f9-e1ce69b591e2");
        HttpEntity<GenQrRequest> entity = new HttpEntity<>(request, headers);
        RestTemplate restTemplate = new RestTemplate();
        log.info("[INFO] [AccountServiceImp] [genQrCode] request to VietQr:" + request.toString());
        try {
            GenQrResponse response = restTemplate.exchange("https://api.vietqr.io/v2/generate", HttpMethod.POST, entity, GenQrResponse.class).getBody();
            log.info("[INFO] [AccountServiceImp] [genQrCode] response to VietQr:" + response);
            return response;
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [genQrCode]: call sang VietQr thất bại " + e.getMessage());
            return null;
        }


    }
}


