package com.tcmarket.api.service.impl;

import com.google.gson.Gson;
import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.BaseResponseBankMsbVa;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.component.ApplicationProperties;
import com.tcmarket.api.component.RedisData;
import com.tcmarket.api.constants.MessageUnit;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.dto.response.*;
import com.tcmarket.api.entity.*;
import com.tcmarket.api.enums.*;
import com.tcmarket.api.reponsitory.*;
import com.tcmarket.api.service.AdminService;
import com.tcmarket.api.service.RedisService;
import com.tcmarket.api.utils.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.tcmarket.api.utils.StringUtils.getRandomTransactionName;

@Service
public class AdminServiceImp implements AdminService {
    private static final Logger log = LoggerFactory.getLogger(UserServiceImp.class);
    private final LeverageRepository leverageRepository;

    private final GroupRepository groupRepository;
    private final SymbolRepository symbolRepository;
    private final GroupSymbolRepository groupSymbolRepository;
    private final UserRepository userRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final AccountTransactionRepository accountTransactionRepository;
    private final GroupMapSymbolRepository groupMapSymbolRepository;
    private final BankAccountAdminRepository bankAccountAdminRepository;
    private final CurrencyAdminRepository currencyAdminRepository;
    private final UserProfileRepository userProfileRepository;

    private final TransactionRequestRepository transactionRequestRepository;
    private final BankAccountRepository bankAccountRepository;
    private final JdbcTemplate jdbcTemplate;
    private final UserOTPRepository userOTPRepository;
    private final JavaMailSender mailSender;
    private final IbRegisterRepository ibRegisterRepository;
    @Value("${admin.email_reply}")
    String mailAdmin;
    private final TcmarketParamRepository tcmarketParamRepository;
    private final TransactionTradeRepository transactionTradeRepository;
    private final RedisService redisService;
    private final TransactionBonusRepository transactionBonusRepository;
    private final BankCodeRepository bankCodeRepository;
    private final ApplicationProperties applicationProperties;
    private final StringRedisTemplate stringRedisTemplate;

    public AdminServiceImp(LeverageRepository leverageRepository, GroupRepository groupRepository, SymbolRepository symbolRepository, GroupSymbolRepository groupSymbolRepository, UserRepository userRepository, JwtTokenUtil jwtTokenUtil, AccountTransactionRepository accountTransactionRepository, GroupMapSymbolRepository groupMapSymbolRepository, BankAccountAdminRepository bankAccountAdminRepository, CurrencyAdminRepository currencyAdminRepository, UserProfileRepository userProfileRepository, TransactionRequestRepository transactionRequestRepository, BankAccountRepository bankAccountRepository, JdbcTemplate jdbcTemplate, UserOTPRepository userOTPRepository, JavaMailSender mailSender, IbRegisterRepository ibRegisterRepository, TcmarketParamRepository tcmarketParamRepository, TransactionTradeRepository transactionTradeRepository, RedisService redisService, TransactionBonusRepository transactionBonusRepository, BankCodeRepository bankCodeRepository, ApplicationProperties applicationProperties, StringRedisTemplate stringRedisTemplate) {
        this.leverageRepository = leverageRepository;
        this.groupRepository = groupRepository;
        this.symbolRepository = symbolRepository;
        this.groupSymbolRepository = groupSymbolRepository;
        this.userRepository = userRepository;
        this.jwtTokenUtil = jwtTokenUtil;
        this.accountTransactionRepository = accountTransactionRepository;
        this.groupMapSymbolRepository = groupMapSymbolRepository;
        this.bankAccountAdminRepository = bankAccountAdminRepository;
        this.currencyAdminRepository = currencyAdminRepository;
        this.userProfileRepository = userProfileRepository;
        this.transactionRequestRepository = transactionRequestRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.userOTPRepository = userOTPRepository;
        this.mailSender = mailSender;
        this.ibRegisterRepository = ibRegisterRepository;
        this.tcmarketParamRepository = tcmarketParamRepository;
        this.transactionTradeRepository = transactionTradeRepository;
        this.redisService = redisService;
        this.transactionBonusRepository = transactionBonusRepository;
        this.bankCodeRepository = bankCodeRepository;
        this.applicationProperties = applicationProperties;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public BaseResponse<List<Leverage>> getAllListLeverage() {
        try {
            List<Leverage> leverageLinkedList = leverageRepository.findAll();
            if (!leverageLinkedList.isEmpty()) {
                log.info("[INFO] [AdminServiceImp] [getListLeverage] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(leverageLinkedList);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListLeverage]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListLeverage]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }
    }

    @Override
    public BaseResponse<?> addGroup(GroupRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getGroupName())) {
            log.error("[ERROR] [AdminServiceImp] [addGroup] " + "GroupName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên nhóm: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "GroupName : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getDescription())) {
            log.error("[ERROR] [AdminServiceImp] [addGroup] " + "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mô tả: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getInitialDeposit())) {
            log.error("[ERROR] [AdminServiceImp] [addGroup] " + "InitialDeposit: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "InitialDeposit: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "InitialDeposit : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getType())) {
            log.error("[ERROR] [AdminServiceImp] [addGroup] " + "Type: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mã QR tiền kỹ thuật số: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "QrCode Digital : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIcon())) {
            log.error("[ERROR] [AdminServiceImp] [addGroup] " + "Type: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mã QR tiền kỹ thuật số: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "QrCode Digital : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        //   validate number InitialDeposit
        if (ValidateRequest.validateInitialDeposit(request.getInitialDeposit())) {
            log.error("[ERROR] [AdminServiceImp] [addGroup] " + request.getInitialDeposit() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getInitialDeposit() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getInitialDeposit() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
        try {
            Group group = new Group();
            group.setGroupName(request.getGroupName());
            group.setInitialDeposit(request.getInitialDeposit());
            group.setDescription(request.getDescription());
            if (GroupEnum.LIVE.getStatus().equals(request.getType().toUpperCase())) {
                group.setType(GroupEnum.LIVE);
            } else {
                group.setType(GroupEnum.DEMO);
            }
            group.setIcon(request.getIcon());
            group.setCreatedDate(new Timestamp(System.currentTimeMillis()));

            groupRepository.save(group);
            return new BaseResponse<>().success(group);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<List<Group>> getListGroup(String type) {
        LinkedList<Group> groupList = new LinkedList<>();
        try {
            if (GroupEnum.LIVE.getStatus().equals(type.toUpperCase())) {
                groupList = groupRepository.filterListAllGroup(GroupEnum.LIVE);
            } else if (GroupEnum.DEMO.getStatus().equals(type.toUpperCase())) {
                groupList = groupRepository.filterListAllGroup(GroupEnum.DEMO);
            } else if (MessageUnit.ALL.equals(type)) {
                groupList = groupRepository.listAllGroup();
            }

            if (!groupList.isEmpty()) {
                log.info("[INFO] [AdminServiceImp] [getAllListGroup] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(groupList);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getAllListGroup]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getAllListGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> deleteGroup(GroupRequest request) {

        try {
            // Truy vẫn xem có tồn tại không?
            Group groupExits = groupRepository.getGroupByGroupId(UUID.fromString(request.getId()));
            // không tồn tại thì báo lỗi
            if (Objects.isNull(groupExits)) {
                log.error("[ERROR] [AdminServiceImp] [deleteGroup] " + request.getId() + " : " + MessageUnit.GROUP_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
            }
            // tồn tại thì update detele_date
            groupExits.setDeletedDate(new Timestamp(System.currentTimeMillis()));
            groupExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            groupRepository.save(groupExits);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [deleteGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateGroup(GroupRequest request) {
        try {
            // Truy vẫn xem group có tồn tại không?
            Group groupExits = groupRepository.getGroupByGroupId(UUID.fromString(request.getId()));
            // không tồn tại thì báo lỗi
            if (Objects.isNull(groupExits)) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + request.getId() + " : " + MessageUnit.GROUP_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
            }
            // empty validate
            if (!ValidateRequest.isNotEmpty(request.getGroupName())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + "GroupName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên nhóm: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "GroupName : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }
            if (!ValidateRequest.isNotEmpty(request.getDescription())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mô tả: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }
            if (!ValidateRequest.isNotEmpty(request.getInitialDeposit())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + "InitialDeposit: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "InitialDeposit: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "InitialDeposit : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }
            if (!ValidateRequest.isNotEmpty(request.getType())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + "Type: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mã QR tiền kỹ thuật số: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "QrCode Digital : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }
            if (!ValidateRequest.isNotEmpty(request.getIcon())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + "Type: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Icon: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Icon field : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }

            //   validate number InitialDeposit
            if (ValidateRequest.validateInitialDeposit(request.getInitialDeposit())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + request.getInitialDeposit() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
                return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getInitialDeposit() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getInitialDeposit() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
            }


            // tồn tại thì update detele_date
            groupExits.setGroupName(request.getGroupName());
            groupExits.setInitialDeposit(request.getInitialDeposit());
            groupExits.setDescription(request.getDescription());
            groupExits.setType(GroupEnum.valueOf(request.getType()));
            groupExits.setIcon(request.getIcon());
            groupExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));

            groupRepository.save(groupExits);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> revertGroup(GroupRequest request) {
        try {
            Optional<Group> groupOptional = groupRepository.findById(UUID.fromString(request.getId()));

            // Không tồn tại thì báo lỗi
            if (!groupOptional.isPresent()) {
                log.error("[ERROR] [AdminServiceImp] [updateGroup] " + request.getId() + " : " + MessageUnit.GROUP_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
            }
            // tồn tại thì update detele_date
            Group groupUpdate = groupOptional.get();
            groupUpdate.setDeletedDate(null);
            groupUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            groupRepository.save(groupUpdate);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [revertGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<LinkedList<MasterRequestResponse>> getListRequestMaster() {
        try {
            List<AccountTransaction> listRequest = accountTransactionRepository.getListRequest();
            List<AccountTransaction> listRequestDetail = accountTransactionRepository.getListDetailRequest();

            if (listRequest.isEmpty()) {
                log.error("[ERROR] [AdminServiceImp] [getListRequestMaster]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            List<MasterRequestResponse> masterRequestResponses = new ArrayList<>();
            for (AccountTransaction accountTransaction : listRequestDetail) {
                MasterRequestResponse masterRequestResponse = new MasterRequestResponse();
                masterRequestResponse.setId(accountTransaction.getId());
                masterRequestResponse.setUser(String.valueOf(accountTransaction.getUser().getId()));
                masterRequestResponse.setTransactionAccount(accountTransaction.getTransactionAccount());
                masterRequestResponse.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                masterRequestResponse.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (accountTransaction.getUpdatedDate() != null) {
                    masterRequestResponse.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }

                masterRequestResponse.setName(accountTransaction.getUser().getName());
                masterRequestResponse.setEmail(accountTransaction.getUser().getEmail());
                masterRequestResponse.setLinkAvatar(accountTransaction.getUser().getLinkAvatar());
                masterRequestResponses.add(masterRequestResponse);
            }
            return new BaseResponse<>().success(masterRequestResponses);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListRequestIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<?> addSymbol(SymbolRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getFullName())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "FullName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "FullName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "FullName : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getExchange())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "Exchange: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Exchange: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Exchange : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getLogoId())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "LogoId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "LogoId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "LogoId : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getBaseCurrencyLogoId())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "BaseCurrencyLogoId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "BaseCurrencyLogoId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "BaseCurrencyLogoId( : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getCurrencyLogoId())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "CurrencyLogoId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "CurrencyLogoId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "CurrencyLogoId : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getDescription())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getType())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "Type: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Type: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Type : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getSubType())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "SubType: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "SubType: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "SubType : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getContractSize())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "ContractSize: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "ContractSize: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "ContractSize : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getAsk())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "Ask: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Ask: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Ask : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getBid())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + "Bid: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Bid: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Bid : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        //   validate number InitialDeposit
        if (ValidateRequest.validateAccountNumber(request.getContractSize())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + request.getContractSize() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getContractSize() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getContractSize() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
        if (ValidateRequest.validateAccountNumber(request.getAsk())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + request.getAsk() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getAsk() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getAsk() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
        if (ValidateRequest.validateAccountNumber(request.getBid())) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol] " + request.getBid() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getBid() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getBid() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }

        try {
            Symbol symbol = new Symbol();
            symbol.setFullName(request.getFullName());
            symbol.setExchange(request.getExchange());
            symbol.setLogoId(request.getLogoId());
            symbol.setBaseCurrencyLogoId(request.getBaseCurrencyLogoId());
            symbol.setCurrencyLogoId(request.getCurrencyLogoId());
            symbol.setDescription(request.getDescription());
            symbol.setType(request.getType());
            symbol.setSubType(request.getSubType());
            symbol.setContractSize(Integer.valueOf(request.getContractSize()));
            symbol.setAsk(Integer.valueOf(request.getAsk()));
            symbol.setBid(Integer.valueOf(request.getBid()));
            symbol.setCreatedDate(new Timestamp(System.currentTimeMillis()));

            symbolRepository.save(symbol);
            return new BaseResponse<>().success(symbol);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addSymbol]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> addGroupSymbol(GroupSymbolRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getGroupSymbol())) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] " + "GroupSymbol: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "GroupSymbol: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "GroupSymbol : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getDescription())) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] " + "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getSpreadMin())) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] " + "Spread Min: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Spread Min: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Spread_min : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getSpreadMax())) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] " + "Spread Max: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Spread Max: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Spread_max : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        //   validate number InitialDeposit
        if (ValidateRequest.validateAccountNumber(request.getSpreadMin())) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] " + "Spread Min: " + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, "Spread Min: " + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, "Spread Min: " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
        if (ValidateRequest.validateAccountNumber(request.getSpreadMax())) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] " + "Spread Max" + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, "Spread Max" + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, "Spread Max" + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }

        // check SpreadMin < SpreadMax
        if (Integer.parseInt(request.getSpreadMin()) >= Integer.parseInt(request.getSpreadMax())) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] : " + MessageUnit.MESSAGE_VI_INVALID_SPREAD);
            return new BaseResponse<>().error(MessageUnit.INVALID_SPREAD, MessageUnit.MESSAGE_VI_INVALID_SPREAD, MessageUnit.MESSAGE_EN_INVALID_SPREAD, null);
        }

        try {
            GroupSymbol groupSymbol = new GroupSymbol();
//            groupSymbol.setSymbol(symbolOptional.get());
            groupSymbol.setGroupSymbol(request.getGroupSymbol());
            groupSymbol.setDescription(request.getDescription());
            groupSymbol.setSpreadMin(Integer.valueOf(request.getSpreadMin()));
            groupSymbol.setSpreadMax(Integer.valueOf(request.getSpreadMax()));
            groupSymbol.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            groupSymbolRepository.save(groupSymbol);

            String sql = "SELECT select_group_symbol_data()";
            String listSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
            TcmarketParam tcmarketParam = tcmarketParamRepository.getMapGroupSymbol();
            tcmarketParam.setTcmarketValue(listSymbol);
            tcmarketParamRepository.save(tcmarketParam);

            return new BaseResponse<>().success(groupSymbol);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addGroupSymbol]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateGroupSymbol(GroupSymbolRequest request) {
        try {
            // Truy vấn xem groupSymbolId có tồn tại không?
            GroupSymbol groupSymbolExits = groupSymbolRepository.getGroupSymbolByGroupSymbolId(UUID.fromString(request.getId()));

            // Nếu không tồn tại thì báo lỗi
            if (Objects.isNull(groupSymbolExits)) {
                log.error("[ERROR] [AdminServiceImp] [updateGroupSymbol] " + request.getId() + " : " + MessageUnit.GROUP_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_EXITS, null);
            }

            // tồn tại thì update_date
            if (request.getGroupSymbol() != "") {
                groupSymbolExits.setGroupSymbol(request.getGroupSymbol());
            }
            if (request.getDescription() != "") {
                groupSymbolExits.setDescription(request.getDescription());
            }
            if (request.getSpreadMin() != "") {
                groupSymbolExits.setSpreadMin(Integer.valueOf(request.getSpreadMin()));
            }
            if (request.getSpreadMax() != "") {
                groupSymbolExits.setSpreadMax(Integer.valueOf(request.getSpreadMax()));
            }
            groupSymbolExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            if (!request.getListSymbol().isEmpty()) {
                request.getListSymbol().forEach(gms -> {
                    // Check symbol ton tai trong db khong
                    Optional<Symbol> symbolOptional = symbolRepository.findById(UUID.fromString(gms.getId()));
                    if (!symbolOptional.isPresent()) {
                        log.error("[ERROR] [AdminServiceImp] [updateGroupSymbol] " + gms.getId() + " : " + MessageUnit.SYMBOL_NOT_EXITS);
                    }
                    GroupMapSymbol groupMapSymbol = new GroupMapSymbol();
                    groupMapSymbol.setGroupSymbol(groupSymbolExits);
                    groupMapSymbol.setSymbol(symbolOptional.get());
                    groupMapSymbol.setCreatedDate(new Timestamp(System.currentTimeMillis()));
                    groupMapSymbolRepository.save(groupMapSymbol);
                });
            }
            groupSymbolRepository.save(groupSymbolExits);

            String sql = "SELECT select_group_symbol_data()";
            String listSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
            TcmarketParam tcmarketParam = tcmarketParamRepository.getMapGroupSymbol();
            tcmarketParam.setTcmarketValue(listSymbol);
            tcmarketParamRepository.save(tcmarketParam);

            return new BaseResponse<>().success(groupSymbolExits);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateGroupSymbol]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> deleteGroupSymbol(GroupSymbolRequest request) {
        try {
            // Truy vấn xem groupSymbolId có tồn tại không?
            GroupSymbol groupSymbolExits = groupSymbolRepository.getGroupSymbolByGroupSymbolId(UUID.fromString(request.getId()));

            // Nếu không tồn tại thì báo lỗi
            if (Objects.isNull(groupSymbolExits)) {
                log.error("[ERROR] [AdminServiceImp] [deleteGroupSymbol] " + request.getId() + " : " + MessageUnit.GROUP_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_EXITS, null);
            }

            // tồn tại thì update deteleted_date
            groupSymbolExits.setDeletedDate(new Timestamp(System.currentTimeMillis()));
            groupSymbolExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            groupSymbolRepository.save(groupSymbolExits);

            String sql = "SELECT select_group_symbol_data()";
            String listSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
            TcmarketParam tcmarketParam = tcmarketParamRepository.getMapGroupSymbol();
            tcmarketParam.setTcmarketValue(listSymbol);
            tcmarketParamRepository.save(tcmarketParam);

            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [deleteGroupSymbol]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateSpread(GroupSymbolRequest request) {
        try {
            // Truy vấn xem groupSymbolId có tồn tại không?
            GroupSymbol groupSymbolExits = groupSymbolRepository.getGroupSymbolByGroupSymbolId(UUID.fromString(request.getId()));

            // Nếu không tồn tại thì báo lỗi
            if (Objects.isNull(groupSymbolExits)) {
                log.error("[ERROR] [AdminServiceImp] [updateSpread] " + request.getId() + " : " + MessageUnit.GROUP_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_EXITS, null);
            }

            if (!ValidateRequest.isNotEmpty(request.getSpreadMin())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroupSymbol] " + "Spread_min: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Spread_min: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Spread_min : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }
            if (!ValidateRequest.isNotEmpty(request.getSpreadMax())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroupSymbol] " + "Spread_max: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Spread_max: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Spread_max : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }

            //   validate number InitialDeposit
            if (ValidateRequest.validateAccountNumber(request.getSpreadMin())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroupSymbol] " + "Spread_min" + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
                return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, "Spread_min" + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, "Spread_min" + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
            }
            if (ValidateRequest.validateAccountNumber(request.getSpreadMax())) {
                log.error("[ERROR] [AdminServiceImp] [updateGroupSymbol] " + "Spread_max" + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
                return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, "Spread_max" + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, "Spread_max" + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
            }

            // check SpreadMin < SpreadMax
            if (Integer.parseInt(request.getSpreadMin()) >= Integer.parseInt(request.getSpreadMax())) {
                log.error("[ERROR] [AdminServiceImp] [addGroupSymbol] : " + MessageUnit.MESSAGE_VI_INVALID_SPREAD);
                return new BaseResponse<>().error(MessageUnit.INVALID_SPREAD, MessageUnit.MESSAGE_VI_INVALID_SPREAD, MessageUnit.MESSAGE_EN_INVALID_SPREAD, null);
            }

            groupSymbolExits.setSpreadMin(Integer.valueOf(request.getSpreadMin()));
            groupSymbolExits.setSpreadMax(Integer.valueOf(request.getSpreadMax()));
            groupSymbolExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            groupSymbolRepository.save(groupSymbolExits);

            String sql = "SELECT select_group_symbol_data()";
            String listSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
            TcmarketParam tcmarketParam = tcmarketParamRepository.getMapGroupSymbol();
            tcmarketParam.setTcmarketValue(listSymbol);
            tcmarketParamRepository.save(tcmarketParam);

            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateSpread]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> addBankAccountAdmin(BankAccountAdminRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getBankAccount())) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin] " + "BankAccount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "BankAccount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "BankAccount : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getBankName())) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin] " + "BankName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "BankName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "BankName : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getBankAddress())) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin] " + "BankAddress: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "BankAddress: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "BankAddress : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getBankCardImage())) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin] " + "BankCardImage: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "BankCardImage: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "BankCardImage : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        try {
            // Check primary account
            BankAccountAdmin checkPrimaryAccount = bankAccountAdminRepository.checkPrimaryBankAccount();

            BankAccountAdmin bankAccountAdmin = new BankAccountAdmin();
            bankAccountAdmin.setBankAccount(request.getBankAccount());
            bankAccountAdmin.setBankName(request.getBankName());
            bankAccountAdmin.setAccountNumber(request.getAccountNumber());
            bankAccountAdmin.setBankAddress(request.getBankAddress());
            bankAccountAdmin.setBankCardImage(request.getBankCardImage());
            bankAccountAdmin.setTypeBankAccountAdmin(BankAccountAdminEnum.BANK);
            bankAccountAdmin.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            if (Objects.isNull(checkPrimaryAccount)) {
                bankAccountAdmin.setPrimaryAccount(1);
            } else {
                if (request.getPrimaryAccount() == 1) {
                    checkPrimaryAccount.setPrimaryAccount(0);
                    bankAccountAdmin.setPrimaryAccount(1);
                    bankAccountAdminRepository.saveAndFlush(checkPrimaryAccount);
                } else {
                    bankAccountAdmin.setPrimaryAccount(0);
                }
            }
            bankAccountAdminRepository.save(bankAccountAdmin);
            return new BaseResponse<>().success(bankAccountAdmin);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateBankorUsdtAccountAdmin(BankAccountAdminRequest request) {
        // Truy vẫn xem có tồn tại không?
        BankAccountAdmin bankAccountAdminExist = bankAccountAdminRepository.getBankAccountAdminId(UUID.fromString(request.getId()));
        // không tồn tại thì báo lỗi
        if (Objects.isNull(bankAccountAdminExist)) {
            log.error("[ERROR] [AdminServiceImp] [updateBankAccountAdmin] " + request.getId() + " : " + MessageUnit.MESSAGE_VI_NO_DATA);
            return new BaseResponse<>().error(MessageUnit.NO_DATA, request.getId() + " : " + MessageUnit.MESSAGE_VI_NO_DATA, request.getId() + " : " + MessageUnit.MESSAGE_EN_NO_DATA, null);
        }

        try {
            bankAccountAdminExist.setBankAccount(request.getBankAccount());
            bankAccountAdminExist.setBankName(request.getBankName());
            bankAccountAdminExist.setAccountNumber(request.getAccountNumber());
            bankAccountAdminExist.setBankAddress(request.getBankAddress());
            bankAccountAdminExist.setBankCardImage(request.getBankCardImage());
            bankAccountAdminExist.setDigitalCurrency(request.getDigitalCurrency());
            bankAccountAdminExist.setAddressDigitalCurrency(request.getAddressDigitalCurrency());
            bankAccountAdminExist.setQrCodeDigitalCurrency(request.getQrCodeDigitalCurrency());

            if (BankAccountAdminEnum.BANK.getType().equals(bankAccountAdminExist.getTypeBankAccountAdmin().getType().toUpperCase())) {
                BankAccountAdmin checkPrimaryAccount = bankAccountAdminRepository.checkPrimaryBankAccount();
                if (request.getPrimaryAccount() == 1) {
                    checkPrimaryAccount.setPrimaryAccount(0);
                    bankAccountAdminExist.setPrimaryAccount(1);
                    bankAccountAdminRepository.saveAndFlush(checkPrimaryAccount);
                } else {
                    BankAccountAdmin checkAccountById = bankAccountAdminRepository.checkPrimaryBankAccountById(UUID.fromString(request.getId()));
                    if (Objects.nonNull(checkAccountById)) {
                        bankAccountAdminExist.setPrimaryAccount(1);
                    } else {
                        bankAccountAdminExist.setPrimaryAccount(0);
                    }
                }
            } else {
                BankAccountAdmin checkPrimaryAccount = bankAccountAdminRepository.checkPrimaryUsdtAccount();
                if (request.getPrimaryAccount() == 1) {
                    checkPrimaryAccount.setPrimaryAccount(0);
                    bankAccountAdminExist.setPrimaryAccount(1);
                    bankAccountAdminRepository.saveAndFlush(checkPrimaryAccount);
                } else {
                    BankAccountAdmin checkAccountById = bankAccountAdminRepository.checkPrimaryUsdtAccountById(UUID.fromString(request.getId()));
                    if (Objects.nonNull(checkAccountById)) {
                        bankAccountAdminExist.setPrimaryAccount(1);
                    } else {
                        bankAccountAdminExist.setPrimaryAccount(0);
                    }
                }
            }

            bankAccountAdminExist.setUpdatedDate(new Timestamp(System.currentTimeMillis()));

            bankAccountAdminRepository.saveAndFlush(bankAccountAdminExist);
            return new BaseResponse<>().success(bankAccountAdminExist);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateBankAccountAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> deleteBankAccountAdmin(BankAccountAdminRequest request) {
        try {
            // Truy vẫn xem có tồn tại không?
            BankAccountAdmin bankAccountAdminExist = bankAccountAdminRepository.getBankAccountAdminId(UUID.fromString(request.getId()));
            // không tồn tại thì báo lỗi
            if (Objects.isNull(bankAccountAdminExist)) {
                log.error("[ERROR] [AdminServiceImp] [deleteBankAccountAdmin] " + request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
            }
            // tồn tại thì update detele_date
            bankAccountAdminExist.setDeletedDate(new Timestamp(System.currentTimeMillis()));
            bankAccountAdminExist.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            bankAccountAdminRepository.save(bankAccountAdminExist);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [deleteBankAccountAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<List<BankAccountAdmin>> getListBankAccountAdmin() {
        try {
            List<BankAccountAdmin> bankAccountAdminList = bankAccountAdminRepository.listAllBankAccountAdmin();
            if (!bankAccountAdminList.isEmpty()) {
                List<BankAccountAdminResponse> bankAccountAdminResponses = new ArrayList<>();
                if (!bankAccountAdminList.isEmpty()) {
                    for (BankAccountAdmin bankAccountAdmin : bankAccountAdminList) {
                        BankAccountAdminResponse bankAccountAdminResponse = new BankAccountAdminResponse();
                        bankAccountAdminResponse.setId(bankAccountAdmin.getId());
                        bankAccountAdminResponse.setBankAccount(bankAccountAdmin.getBankAccount());
                        bankAccountAdminResponse.setBankName(bankAccountAdmin.getBankName());
                        bankAccountAdminResponse.setBankAddress(bankAccountAdmin.getBankAddress());
                        bankAccountAdminResponse.setBankCardImage(bankAccountAdmin.getBankCardImage());
                        bankAccountAdminResponse.setDigitalCurrency(bankAccountAdmin.getDigitalCurrency());
                        bankAccountAdminResponse.setTypeBankAccountAdmin(String.valueOf(bankAccountAdmin.getTypeBankAccountAdmin()));
                        bankAccountAdminResponse.setAddressDigitalCurrency(bankAccountAdmin.getAddressDigitalCurrency());
                        bankAccountAdminResponse.setQrCodeDigitalCurrency(bankAccountAdmin.getQrCodeDigitalCurrency());
                        bankAccountAdminResponse.setAccountNumber(bankAccountAdmin.getAccountNumber());
                        bankAccountAdminResponse.setPrimaryAccount(bankAccountAdmin.getPrimaryAccount());
                        bankAccountAdminResponse.setCreatedDate(DateUtils.convertTimestampToDate(bankAccountAdmin.getCreatedDate(), MessageUnit.FORMAT_DATE));
                        if (bankAccountAdmin.getUpdatedDate() != null) {
                            bankAccountAdminResponse.setUpdatedDate(DateUtils.convertTimestampToDate(bankAccountAdmin.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                        }
                        bankAccountAdminResponses.add(bankAccountAdminResponse);
                    }
                }
                log.info("[INFO] [AdminServiceImp] [getListBankAccountAdmin] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(bankAccountAdminResponses);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListBankAccountAdmin]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListBankAccountAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }
    }

    @Override
    public BaseResponse<?> addCurrencyAdmin(CurrencyAdminRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getCurrency())) {
            log.error("[ERROR] [AdminServiceImp] [addCurrencyAdmin] " + "Currency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Currency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Currency : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getAmount())) {
            log.error("[ERROR] [AdminServiceImp] [addCurrencyAdmin] " + "Amount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Amount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Amount : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getDescription())) {
            log.error("[ERROR] [AdminServiceImp] [addCurrencyAdmin] " + "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        try {
            CurrencyAdmin currencyAdmin = new CurrencyAdmin();
            currencyAdmin.setCurrency(request.getCurrency());
            currencyAdmin.setAmount(request.getAmount());
            currencyAdmin.setDescription(request.getDescription());
            currencyAdmin.setCreatedDate(new Timestamp(System.currentTimeMillis()));

            currencyAdminRepository.save(currencyAdmin);
            return new BaseResponse<>().success(currencyAdmin);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateCurrencyAdmin(CurrencyAdminRequest request) {
        // Truy vẫn xem có tồn tại không?
        CurrencyAdmin currencyAdminExist = currencyAdminRepository.getCurrencyAdminId(UUID.fromString(request.getId()));
        // không tồn tại thì báo lỗi
        if (Objects.isNull(currencyAdminExist)) {
            log.error("[ERROR] [AdminServiceImp] [updateCurrencyAdmin] " + request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS);
            return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
        }
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getCurrency())) {
            log.error("[ERROR] [AdminServiceImp] [updateCurrencyAdmin] " + "Currency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Currency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Currency : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getAmount())) {
            log.error("[ERROR] [AdminServiceImp] [updateCurrencyAdmin] " + "Amount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Amount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Amount : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getDescription())) {
            log.error("[ERROR] [AdminServiceImp] [updateCurrencyAdmin] " + "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Description: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        try {
            currencyAdminExist.setCurrency(request.getCurrency());
            currencyAdminExist.setAmount(request.getAmount());
            currencyAdminExist.setDescription(request.getDescription());
            currencyAdminExist.setUpdatedDate(new Timestamp(System.currentTimeMillis()));

            currencyAdminRepository.save(currencyAdminExist);
            return new BaseResponse<>().success(currencyAdminExist);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateCurrencyAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> deleteCurrencyAdmin(CurrencyAdminRequest request) {
        try {
            // Truy vẫn xem có tồn tại không?
            CurrencyAdmin currencyAdminExist = currencyAdminRepository.getCurrencyAdminId(UUID.fromString(request.getId()));
            // không tồn tại thì báo lỗi
            if (Objects.isNull(currencyAdminExist)) {
                log.error("[ERROR] [AdminServiceImp] [deleteCurrencyAdmin] " + request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
            }
            // tồn tại thì update detele_date
            currencyAdminExist.setDeletedDate(new Timestamp(System.currentTimeMillis()));
            currencyAdminExist.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            currencyAdminRepository.save(currencyAdminExist);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [deleteCurrencyAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListCurrencyAdmin(Integer page, Integer size) {

        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(currencyAdminRepository.countCurrencyAdmin());
            pageResponse.setPage(page);
            pageResponse.setSize(size);
            Pageable pageable = PageRequest.of(page, size);

            List<CurrencyAdmin> currencyAdminList = currencyAdminRepository.listAllCurrencyAdmin();

            if (!currencyAdminList.isEmpty()) {
                List<CurrencyAdminResponse> currencyAdminResponseList = new ArrayList<>();

                currencyAdminList.stream().forEach(currency -> {
                    CurrencyAdminResponse currencyAdminResponse = new CurrencyAdminResponse();
                    currencyAdminResponse.setId(currency.getId());
                    currencyAdminResponse.setCurrency(currency.getCurrency());
                    currencyAdminResponse.setAmount(currency.getAmount());
                    currencyAdminResponse.setDescription(currency.getDescription());
                    currencyAdminResponse.setCreatedDate(DateUtils.convertTimestampToDate(currency.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (currency.getUpdatedDate() != null) {
                        currencyAdminResponse.setUpdatedDate(DateUtils.convertTimestampToDate(currency.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    currencyAdminResponseList.add(currencyAdminResponse);
                });
                pageResponse.setList(currencyAdminResponseList);
                log.info("[INFO] [AdminServiceImp] [getListCurrencyAdmin] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListCurrencyAdmin]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListCurrencyAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }
    }

    @Override
    public BaseResponse<?> addSymbolsToGroup(SymbolJoinGroupRequest request) {
        try {
            GroupSymbol groupSymbol = groupSymbolRepository.getGroupSymbolByGroupSymbolId(request.getGroupSymbol());
            // Nếu không tồn tại thì báo lỗi
            if (Objects.isNull(groupSymbol)) {
                log.error("[ERROR] [AdminServiceImp] [addSymbolsToGroup] " + request.getGroupSymbol() + " : " + MessageUnit.GROUP_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_EXITS, request.getGroupSymbol() + " : " + MessageUnit.MESSAGE_VI_GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_EXITS, null);
            }
            for (UUID symbolName : request.getSymbol()) {
                Optional<Symbol> symbol = symbolRepository.findById(symbolName);

                if (Objects.nonNull(symbol)) {
                    GroupMapSymbol groupMapSymbol = new GroupMapSymbol();
                    groupMapSymbol.setGroupSymbol(groupSymbol);
                    groupMapSymbol.setSymbol(symbol.get());
                    groupMapSymbol.setCreatedDate(new Timestamp(System.currentTimeMillis()));
                    groupMapSymbolRepository.save(groupMapSymbol);
                }
            }
            String sql = "SELECT select_group_symbol_data()";
            String listSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
            TcmarketParam tcmarketParam = tcmarketParamRepository.getMapGroupSymbol();
            tcmarketParam.setTcmarketValue(listSymbol);
            tcmarketParamRepository.save(tcmarketParam);

            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addSymbolsToGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> deleteSymbolsToGroup(SymbolJoinGroupRequest request) {
        try {
            GroupSymbol groupSymbol = groupSymbolRepository.getGroupSymbolByGroupSymbolId(request.getGroupSymbol());
            // Nếu không tồn tại thì báo lỗi
            if (Objects.isNull(groupSymbol)) {
                log.error("[ERROR] [AdminServiceImp] [deleteSymbolsToGroup] " + request.getGroupSymbol() + " : " + MessageUnit.GROUP_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_EXITS, request.getGroupSymbol() + " : " + MessageUnit.MESSAGE_VI_GROUP_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_GROUP_EXITS, null);
            }

            for (UUID symbolId : request.getSymbol()) {
                GroupMapSymbol groupMapSymbol = groupMapSymbolRepository.findBySymbolOnGroupSymbol(symbolId, request.getGroupSymbol());
                if (Objects.nonNull(groupMapSymbol)) {
                    groupMapSymbol.setDeletedDate(new Timestamp(System.currentTimeMillis()));
                    groupMapSymbolRepository.saveAndFlush(groupMapSymbol);
                } else {
                    log.error("[ERROR] [AdminServiceImp] [deleteSymbolsToGroup]: " + request.getSymbol() + "không tồn tại trong group!");
                }
            }
            String sql = "SELECT select_group_symbol_data()";
            String listSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
            TcmarketParam tcmarketParam = tcmarketParamRepository.getMapGroupSymbol();
            tcmarketParam.setTcmarketValue(listSymbol);
            tcmarketParamRepository.save(tcmarketParam);

            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [deleteSymbolsToGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    @Override
    public BaseResponse<?> addUSDTAccountAdmin(BankAccountAdminRequest request) {
        if (!ValidateRequest.isNotEmpty(request.getDigitalCurrency())) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin] " + "DigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "DigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "DigitalCurrency : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        if (!ValidateRequest.isNotEmpty(request.getAddressDigitalCurrency())) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin] " + "AddressDigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "AddressDigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "AddressDigitalCurrency : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getQrCodeDigitalCurrency())) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin] " + "QrCodeDigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "QrCodeDigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "QrCodeDigitalCurrency : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        try {
            BankAccountAdmin checkPrimaryAccount = bankAccountAdminRepository.checkPrimaryUsdtAccount();

            BankAccountAdmin bankAccountAdmin = new BankAccountAdmin();
            bankAccountAdmin.setDigitalCurrency(request.getDigitalCurrency());
            bankAccountAdmin.setTypeBankAccountAdmin(BankAccountAdminEnum.USDT);
            bankAccountAdmin.setAddressDigitalCurrency(request.getAddressDigitalCurrency());
            bankAccountAdmin.setQrCodeDigitalCurrency(request.getQrCodeDigitalCurrency());
            if (Objects.isNull(checkPrimaryAccount)) {
                bankAccountAdmin.setPrimaryAccount(1);
            } else {
                if (request.getPrimaryAccount() == 1) {
                    checkPrimaryAccount.setPrimaryAccount(0);
                    bankAccountAdmin.setPrimaryAccount(1);
                    bankAccountAdminRepository.saveAndFlush(checkPrimaryAccount);
                } else {
                    bankAccountAdmin.setPrimaryAccount(0);
                }
            }
            bankAccountAdmin.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            bankAccountAdmin.setExpiryDate(new Timestamp(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(365 * 24 * 60)));
            bankAccountAdminRepository.save(bankAccountAdmin);
            return new BaseResponse<>().success(bankAccountAdmin);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addBankAccountAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<List<IbRequestResponse>> getListRequestIb() {
        try {
            List<User> userList = userRepository.getRequestIb();
            if (userList.isEmpty()) {
                log.error("[ERROR] [AdminServiceImp] [getListRequestIb]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            List<IbRequestResponse> ibRequestResponses = new ArrayList<>();
            for (User user : userList) {
                IbRequestResponse ibRequestResponse = new IbRequestResponse();
                ibRequestResponse.setId(user.getId());
                ibRequestResponse.setName(user.getName());
                ibRequestResponse.setPhoneNumber(user.getPhoneNumber());
                ibRequestResponse.setEmail(user.getEmail());
                ibRequestResponse.setRequestIb(String.valueOf(user.getRequestIb()));
                ibRequestResponse.setLinkAvatar(user.getLinkAvatar());
                ibRequestResponse.setCreatedDate(DateUtils.convertTimestampToDate(user.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (user.getUpdatedDate() != null) {
                    ibRequestResponse.setUpdatedDate(DateUtils.convertTimestampToDate(user.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                ibRequestResponses.add(ibRequestResponse);
            }
            return new BaseResponse<>().success(ibRequestResponses);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListRequestIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> approveRequestIb(ApproveIbRequest request) {

        try {
            // Check user ton tai trong db khong
            Optional<User> isCheckUserExits = userRepository.findById(UUID.fromString(request.getId()));
            User userUpdate = isCheckUserExits.get();

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AdminServiceImp] [approveRequestIb] " + ": user id không tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            if (IbRequestEnum.SUCCESS.getType().equalsIgnoreCase(String.valueOf(userUpdate.getRequestIb()))) {
                log.error("[ERROR] [AdminServiceImp] [approveRequestIb] " + "RequestIB: " + MessageUnit.MESSAGE_VI_ACCOUNT_WAS_IB);
                return new BaseResponse<>().error(MessageUnit.ACCOUNT_WAS_IB, "RequestIB: " + MessageUnit.MESSAGE_VI_ACCOUNT_WAS_IB, "RequestMaster : " + MessageUnit.MESSAGE_EN_ACCOUNT_WAS_IB, null);
            }

            if (IbRequestEnum.APPROVE.getType().equalsIgnoreCase(request.getChoice())) {
                userUpdate.setRequestIb(IbRequestEnum.SUCCESS);
                userUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                userRepository.saveAndFlush(userUpdate);
                return new BaseResponse<>().success(userUpdate);
            }

            if (IbRequestEnum.CANCEL.getType().equalsIgnoreCase(String.valueOf(request.getChoice()))) {
                userUpdate.setRequestIb(IbRequestEnum.REQUEST.valueOf(RequestMasterEnum.CANCEL.getType()));
                userUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                userRepository.saveAndFlush(userUpdate);
                return new BaseResponse<>().error(MessageUnit.CANCEL_ACCOUNT_MASTER, "RequestMaster: " + MessageUnit.MESSAGE_VI_CANCEL_ACCOUNT_MASTER, "RequestMaster : " + MessageUnit.MESSAGE_EN_CANCEL_ACCOUNT_MASTER, null);
            }
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [approveRequestIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getRequestIbByAdmin(UUID id) {
        try {
            User user = userRepository.getUserRequestIb(id);
            if (Objects.nonNull(user)) {
                IbRequestResponse ibRequestResponse = new IbRequestResponse();
                ibRequestResponse.setId(user.getId());
                ibRequestResponse.setName(user.getName());
                ibRequestResponse.setPhoneNumber(user.getPhoneNumber());
                ibRequestResponse.setEmail(user.getEmail());
                ibRequestResponse.setRequestIb(String.valueOf(user.getRequestIb()));
                ibRequestResponse.setLinkAvatar(user.getLinkAvatar());
                ibRequestResponse.setCreatedDate(DateUtils.convertTimestampToDate(user.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (user.getUpdatedDate() != null) {
                    ibRequestResponse.setUpdatedDate(DateUtils.convertTimestampToDate(user.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                log.info("[INFO] [AdminServiceImp] [getRequestIbByAdmin] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(ibRequestResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getRequestIbByAdmin]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getRequestIbByAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListParentIb(UUID id, Integer page, Integer size) {
        try {
            // Check user ton tai trong db khong
            User user = userRepository.findById(id).get();
            if (Objects.isNull(user)) {
                log.error("[ERROR] [AdminServiceImp] [getListParentIb] " + id + " : " + MessageUnit.USER_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_NO_EXITS, " : " + MessageUnit.MESSAGE_VI_USER_NO_EXITS, " : " + MessageUnit.MESSAGE_EN_USER_NO_EXITS, null);
            }
            IB isCheckUserExists = ibRegisterRepository.checkUserIdExists(user.getUserIb());
            if (Objects.isNull(isCheckUserExists)) {
                log.error("[ERROR] [AdminServiceImp] [getListParentIb] " + id + " : " + MessageUnit.USER_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_NO_EXITS, " : " + MessageUnit.MESSAGE_VI_USER_NO_EXITS, " : " + MessageUnit.MESSAGE_EN_USER_NO_EXITS, null);
            }

            int offset = page * size;
            String sql = "SELECT * FROM list_parent_ib_and_name(?) OFFSET (?) LIMIT (?)";
            List<Map<String, Object>> listParent = jdbcTemplate.queryForList(sql, user.getUserIb(), offset, size);

            String sqlCountRecord = "SELECT count(result_user_id) from list_parent_ib('" + user.getUserIb() + "')";
            int total = jdbcTemplate.queryForObject(sqlCountRecord, Integer.class);

            ListParentResponse parentResponse = new ListParentResponse();
            parentResponse.setTotal(total);
            parentResponse.setSize(size);
            parentResponse.setPage(page);
            parentResponse.setParentObjectResponses(new ArrayList<>());
            for (Map<String, Object> row : listParent) {
                ParentObjectResponse parent = new ParentObjectResponse();
                parent.setUserId((UUID) row.get("user_id"));
                parent.setName((String) row.get("name"));
                parentResponse.getParentObjectResponses().add(parent);
            }

            if (!listParent.isEmpty()) {
                log.info("[INFO] [AdminServiceImp] [getListParentIb] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(parentResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListParentIb]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<?> moveCaseIb(UUID clientId, UUID parentId) {
        // Check clientId ton tai trong db khong
        User ib = userRepository.findById(clientId).get();
        IB isCheckUserExists = ibRegisterRepository.checkUserIdExists(ib.getUserIb());
        if (Objects.isNull(isCheckUserExists)) {
            log.error("[ERROR] [AdminServiceImp] [moveCaseIb] " + clientId + " : " + MessageUnit.USER_NO_EXITS);
            return new BaseResponse<>().error(MessageUnit.USER_NO_EXITS, " : " + MessageUnit.MESSAGE_VI_USER_NO_EXITS, " : " + MessageUnit.MESSAGE_EN_USER_NO_EXITS, null);
        }

        // Check parentId có tồn tại trong list parent
        String sqlCheck = "SELECT * FROM list_parent_ib_and_name(?) where user_id = (?)";
        List<Map<String, Object>> checkParent = jdbcTemplate.queryForList(sqlCheck, ib.getUserIb(), parentId);

        if (checkParent.isEmpty()) {
            log.info("[INFO] [AdminServiceImp] [moveCaseIb] : ParentId không tồn tại trong danh sách!!");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
        User parent = userRepository.findById(parentId).get();

        String sql = "SELECT move_node('" + ib.getUserIb() + "', '" + parent.getUserIb() + "')";
        String listTreeIB = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

        log.info("[INFO] [AdminServiceImp] [moveCaseIb] : Chuyển thành công!!");
        return new BaseResponse<>().success(listTreeIB);

    }

    @Override
    public BaseResponse<PageResponse> getListTcmarketParam(Integer page, Integer size) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(tcmarketParamRepository.countRecord());
            pageResponse.setSize(size);
            pageResponse.setPage(page);

            Pageable pageable = PageRequest.of(page, size);
            List<TcmarketParam> listTcmarketParam = tcmarketParamRepository.getListTcmarketParam(pageable);

            if (!listTcmarketParam.isEmpty()) {
                List<TcMarketParamResponse> tcMarketParamResponses = new ArrayList<>();
                listTcmarketParam.stream().forEach(tcmarketParam -> {
                    TcMarketParamResponse tcMarketParamResponse = new TcMarketParamResponse();
                    tcMarketParamResponse.setId(tcmarketParam.getId());
                    tcMarketParamResponse.setTcmarketKey(tcmarketParam.getTcmarketKey());
                    tcMarketParamResponse.setTcmarketValue(tcmarketParam.getTcmarketValue());
                    tcMarketParamResponse.setTcmarketDescription(tcmarketParam.getTcmarketDescription());
                    tcMarketParamResponse.setCreatedDate(DateUtils.convertTimestampToDate(tcmarketParam.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (tcmarketParam.getUpdatedDate() != null) {
                        tcMarketParamResponse.setUpdatedDate(DateUtils.convertTimestampToDate(tcmarketParam.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    tcMarketParamResponses.add(tcMarketParamResponse);
                });
                pageResponse.setList(tcMarketParamResponses);
                log.info("[INFO] [AdminServiceImp] [getListTcmarketParam] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListTcmarketParam]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListTcmarketParam]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateTcmarketParam(TcmarketParamRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getTcmarketKey())) {
            log.error("[ERROR] [AdminServiceImp] [addTcmarketParam] " + "TcmarketKey: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "TcmarketKey: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "TcmarketKey : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getTcmarketValue())) {
            log.error("[ERROR] [AdminServiceImp] [addTcmarketParam] " + "TcmarketValue: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "TcmarketValue: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "TcmarketValue : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getTcmarketDescription())) {
            log.error("[ERROR] [AdminServiceImp] [addTcmarketParam] " + "Mô tả: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mô tả: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        try {
            // Truy vấn id có tồn tại không?
            Optional<TcmarketParam> isCheckExistsTcmarketParam = tcmarketParamRepository.findById(request.getId());
            // không tồn tại thì báo lỗi
            if (Objects.isNull(isCheckExistsTcmarketParam)) {
                log.error("[ERROR] [AdminServiceImp] [updateTcmarketParam] " + request.getId() + " : " + MessageUnit.MESSAGE_VI_ID_NOT_EXITS);
                return new BaseResponse<>().error(MessageUnit.ID_NOT_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_VI_ID_NOT_EXITS, request.getId() + " : " + MessageUnit.MESSAGE_EN_ID_NOT_EXITS, null);
            }
            // tồn tại thì update
            TcmarketParam tcmarketParam = isCheckExistsTcmarketParam.get();
            tcmarketParam.setTcmarketKey(request.getTcmarketKey());
            tcmarketParam.setTcmarketValue(request.getTcmarketValue());
            tcmarketParam.setTcmarketDescription(request.getTcmarketDescription());
            tcmarketParam.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            tcmarketParamRepository.saveAndFlush(tcmarketParam);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateTcmarketParam]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> addTcmarketParam(TcmarketParamRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getTcmarketKey())) {
            log.error("[ERROR] [AdminServiceImp] [addTcmarketParam] " + "TcmarketKey: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "TcmarketKey: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "TcmarketKey : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getTcmarketValue())) {
            log.error("[ERROR] [AdminServiceImp] [addTcmarketParam] " + "TcmarketValue: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "TcmarketValue: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "TcmarketValue : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getTcmarketDescription())) {
            log.error("[ERROR] [AdminServiceImp] [addTcmarketParam] " + "Mô tả: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mô tả: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Description : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        try {
            TcmarketParam tcmarketParam = new TcmarketParam();
            tcmarketParam.setTcmarketKey(request.getTcmarketKey());
            tcmarketParam.setTcmarketValue(request.getTcmarketValue());
            tcmarketParam.setTcmarketDescription(request.getTcmarketDescription());
            tcmarketParam.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            tcmarketParamRepository.save(tcmarketParam);
            return new BaseResponse<>().success(tcmarketParam);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addTcmarketParam]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListGroupAdmin() {
        try {
            LinkedList<Group> groupList = new LinkedList<>();
            groupList = groupRepository.listAllGroup();

            if (!groupList.isEmpty()) {
                LinkedList<GroupAdminResponse> listGroupAdminResponses = new LinkedList<>();

                for (Group group : groupList) {
                    GroupAdminResponse groupAdminResponses = new GroupAdminResponse();
                    groupAdminResponses.setId(String.valueOf(group.getId()));
                    groupAdminResponses.setGroupName(group.getGroupName());
                    groupAdminResponses.setDescription(group.getDescription());
                    groupAdminResponses.setInitialDeposit(group.getInitialDeposit());
                    groupAdminResponses.setType(String.valueOf(group.getType()));
                    groupAdminResponses.setIcon(group.getIcon());
                    groupAdminResponses.setCreatedDate(DateUtils.convertTimestampToDate(group.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (group.getUpdatedDate() != null) {
                        groupAdminResponses.setUpdatedDate(DateUtils.convertTimestampToDate(group.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    listGroupAdminResponses.add(groupAdminResponses);
                }
                ;
                log.info("[INFO] [AdminServiceImp] [getListGroupAdmin] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(listGroupAdminResponses);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListGroupAdmin]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListGroupAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListUserEmail(String nameOrEmail) {
        String convert = "'" + nameOrEmail + "'";
        try {
            String sql = "SELECT search_user_or_email(" + convert + ")";
            String listUser = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

            Gson json = new Gson();
            Object convertJSON = json.fromJson(listUser, Object.class);

            if (Objects.isNull(convertJSON)) {
                log.error("[ERROR] [AdminServiceImp] [getListUserEmail]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {

            log.error("[ERROR] [AdminServiceImp] [getListUserEmail]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> changePasswordCustomer(ChangePasswordCustomerRequest request) {
        try {
            // Check user ton tai trong db khong
            Optional<User> isCheckUserExits = userRepository.findById(request.getUserId());
            User userUpdate = isCheckUserExits.get();

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AdminServiceImp] [changePasswordCustomer] " + ": user id không tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            if (!ValidateRequest.isNotEmpty(request.getPassword())) {
                log.error("[ERROR] [AdminServiceImp] [changePasswordCustomer] " + "Password: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mật khẩu : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Password: " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

            }
            if (!request.getPassword().equals(request.getConfirmPassword())) {
                log.error("[ERROR] [AdminServiceImp] [changePasswordCustomer] " + request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS);
                return new BaseResponse<>().error(MessageUnit.NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_EN_NO_MATCHING_FIELDS, null);
            }
            userUpdate.setPassword(request.getPassword());
            userUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            userRepository.saveAndFlush(userUpdate);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [approveRequestIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    @Override
    public BaseResponse<Page<LinkedList<PageResponse>>> getListUserEKYC(Integer pageNumber, Integer pageSize) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(userProfileRepository.countListProfilePending());
            pageResponse.setSize(pageSize);
            pageResponse.setPage(pageNumber);
            Pageable pageable = PageRequest.of(pageNumber, pageSize);

            List<User> userList = userRepository.getListUserDetail(pageable);

            List<GetListEkycResponse> getListEkycResponses = new ArrayList<>();

            if (!userList.isEmpty()) {
                for (User user : userList) {
                    GetListEkycResponse userEkyc = new GetListEkycResponse();
                    userEkyc.setId(user.getId());
                    userEkyc.setUserIb(user.getUserIb());
                    userEkyc.setName(user.getName());
                    userEkyc.setEmail(user.getEmail());
                    userEkyc.setPhoneNumber(user.getPhoneNumber());
                    if (user.getVerifyOTP() != null) {
                        userEkyc.setVerifyOTP(DateUtils.convertTimestampToDate(user.getVerifyOTP(), MessageUnit.FORMAT_DATE));
                    }
                    userEkyc.setRequestIb(String.valueOf(user.getRequestIb()));
                    userEkyc.setIsAdmin(user.getIsAdmin());
                    userEkyc.setLinkAvatar(user.getLinkAvatar());
                    userEkyc.setCreatedDate(DateUtils.convertTimestampToDate(user.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (user.getUpdatedDate() != null) {
                        userEkyc.setUpdatedDate(DateUtils.convertTimestampToDate(user.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }

                    userEkyc.setStatus(String.valueOf(user.getStatus()));


                    if (!user.getUserProfile().isEmpty()) {
                        Set<UserProfile> list = user.getUserProfile().stream().filter(u -> UserProfilEnum.PENDING.equals(u.getVerifyIdentity())).collect(Collectors.toSet());
                        Set<UserDetailResponse.UserProfile> userProfiles = new HashSet<>();
                        list.stream().forEach(userProfile1 -> {
                            UserDetailResponse.UserProfile userProfile = new UserDetailResponse.UserProfile();
                            userProfile.setId(userProfile1.getId());
                            userProfile.setCountry(userProfile1.getCountry());
                            userProfile.setCity(userProfile1.getCity());
                            userProfile.setDistrict(userProfile1.getDistrict());
                            userProfile.setAddress(userProfile1.getAddress());
                            userProfile.setTypeIdentity(userProfile1.getTypeIdentity().getStatus());
                            userProfile.setIdentifyName(userProfile1.getIdentifyName());
                            userProfile.setIdentifyNumber(userProfile1.getIdentifyNumber());
                            userProfile.setIssueDate(userProfile1.getIssueDate());
                            userProfile.setIssuePlace(userProfile1.getIssuePlace());
                            userProfile.setFrontIdentityImage(userProfile1.getFrontIdentityImage());
                            userProfile.setBehideIdentityImage(userProfile1.getBehideIdentityImage());
                            userProfile.setVerifyIdentity(userProfile1.getVerifyIdentity().getStatus());
                            if (userProfile1.getCreatedDate() != null) {
                                userProfile.setCreatedDate(DateUtils.convertTimestampToDate(userProfile1.getCreatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            if (userProfile1.getUpdatedDate() != null) {
                                userProfile.setUpdatedDate(DateUtils.convertTimestampToDate(userProfile1.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                            }

                            userProfiles.add(userProfile);
                        });
                        userEkyc.setUserProfiles(userProfiles);
                    }
                    if (!user.getBankAccounts().isEmpty()) {
                        List<UserDetailResponse.BankAccount> accounts = new ArrayList<>();
                        Set<BankAccount> list = user.getBankAccounts();
                        list.stream().forEach(accountBank -> {
                            UserDetailResponse.BankAccount account = new UserDetailResponse.BankAccount();
                            account.setId(String.valueOf(accountBank.getId()));
                            account.setBankName(accountBank.getBankName());
                            account.setAccountName(accountBank.getAccountName());
                            account.setAccountNumber(accountBank.getAccountNumber());
                            account.setTypeBankAccount(accountBank.getTypeBankAccount().getType());
                            account.setAddressDigitalCurrency(accountBank.getAddressDigitalCurrency());
                            account.setNetworkDigitalCurrency(accountBank.getNetworkDigitalCurrency());
                            account.setQrCodeDigital(accountBank.getQrCodeDigital());
                            if (accountBank.getCreatedDate() != null) {
                                account.setCreatedDate(DateUtils.convertTimestampToDate(accountBank.getCreatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            if (accountBank.getUpdatedDate() != null) {

                                account.setUpdatedDate(DateUtils.convertTimestampToDate(accountBank.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                            }


                            accounts.add(account);
                        });
                        userEkyc.setBankAccounts(accounts);
                    }
                    if (!user.getAccountTransactions().isEmpty()) {
                        List<UserDetailResponse.TransactionAccount> accounts = new ArrayList<>();
                        Set<AccountTransaction> list = user.getAccountTransactions();
                        list.stream().forEach(accountTransaction -> {
                            UserDetailResponse.TransactionAccount account = new UserDetailResponse.TransactionAccount();
                            account.setId(accountTransaction.getId());
                            account.setTransactionAccount(accountTransaction.getTransactionAccount());
                            account.setCurrency(String.valueOf(accountTransaction.getCurrency()));
                            account.setBalance(accountTransaction.getBalance());
                            account.setLeverageCode(accountTransaction.getLeverageCode());
                            account.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                            if (accountTransaction.getCreatedDate() != null) {
                                account.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            if (accountTransaction.getUpdatedDate() != null) {
                                account.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            account.setEquity(accountTransaction.getEquity());
                            account.setMargin(accountTransaction.getMargin());
                            account.setCredit(accountTransaction.getCredit());
                            account.setForWithdrawal(accountTransaction.getForWithdrawal());
                            account.setGroupName(accountTransaction.getGroup().getGroupName());
                            account.setGroupType(String.valueOf(accountTransaction.getGroup().getType()));
                            account.setGroupIcon(accountTransaction.getGroup().getIcon());
                            accounts.add(account);
                        });
                        userEkyc.setTransactionAccounts(accounts);
                    }
                    getListEkycResponses.add(userEkyc);
                }
                pageResponse.setList(getListEkycResponses);
                log.info("[INFO] [AdminServiceImp] [getListUserEKYC] : Lấy danh sách thành công danh sách tài khoản!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListUserEKYC]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListUserEKYC]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getSymbolWithoutGroup(HttpServletRequest request) {
        try {
            String sql = "SELECT get_symbols_without_group()";
            String dataSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

            Map<String, String> dataMap = getAllStringData();
            JSONObject jsonRedis = mapToJsonObject(dataMap);

            JSONArray jsonObject = new JSONArray(dataSymbol);

            for (int i = 0; i < jsonObject.length(); i++) {
                JSONObject symbol = jsonObject.getJSONObject(i);
                String exchange = symbol.getString(MessageUnit.FIELD_EXCHANGE_JSON);
                String symbolCode = symbol.getString(MessageUnit.FIELD_SYMBOL_CODE_JSON);

                String keyInJsonBid = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_BID_JSON;
                String keyInJsonSpread = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_SPREAD_JSON;
                String keyInJsonChp = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_CHP_JSON;

                double noneValue = 0.0;
                if (jsonRedis.has(keyInJsonBid) && jsonRedis.has(keyInJsonSpread)) {
                    String bidValue = jsonRedis.getString(keyInJsonBid);
                    String spreadValue = jsonRedis.getString(keyInJsonSpread);
                    double doubleBidValue = Double.parseDouble(bidValue);
                    int spreadRandom = Integer.parseInt(spreadValue);
                    symbol.put(MessageUnit.FIELD_BID_JSON, doubleBidValue);
                    symbol.put(MessageUnit.FIELD_SPREAD_JSON, spreadRandom);
                    double doubleAskValue = doubleBidValue + spreadRandom;
                    symbol.put(MessageUnit.FIELD_ASK_JSON, doubleAskValue);
                } else {
                    symbol.put(MessageUnit.FIELD_BID_JSON, noneValue);
                    symbol.put(MessageUnit.FIELD_ASK_JSON, noneValue);
                    symbol.put(MessageUnit.FIELD_SPREAD_JSON, noneValue);
                }

                if (jsonRedis.has(keyInJsonChp)) {
                    String chpValue = jsonRedis.getString(keyInJsonChp);
                    double doubleChpValue = Double.parseDouble(chpValue);
                    symbol.put(MessageUnit.FIELD_CHP_JSON, doubleChpValue);
                } else {
                    symbol.put(MessageUnit.FIELD_CHP_JSON, noneValue);
                }
            }
            String jsonString = jsonObject.toString();
            Gson gson = new Gson();
            Object convertJSON = gson.fromJson(jsonString, Object.class);

            if (Objects.isNull(convertJSON)) {
                log.error("[ERROR] [AdminServiceImp] [getSymbolWithoutGroup]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    private JSONObject mapToJsonObject(Map<String, String> dataMap) {
        JSONObject jsonObject = new JSONObject();
        for (Map.Entry<String, String> entry : dataMap.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            jsonObject.put(key, value);
        }
        return jsonObject;
    }

    private Map<String, String> getAllStringData() {
        Set<String> keys = stringRedisTemplate.keys("*");
        List<String> stringValues = stringRedisTemplate.opsForValue().multiGet(keys);
        Map<String, String> stringData = new HashMap<>();
        int i = 0;
        for (String key : keys) {
            stringData.put(key, stringValues.get(i));
            i++;
        }
        return stringData;
    }

    @Override
    public BaseResponse<UserDetailResponse> getUserDetailById(UUID id) {
        try {
            Optional<User> userDetailOptional = userRepository.findById(id);
            if (!userDetailOptional.isPresent()) {
                log.error("[ERROR] [AdminServiceImp] [getListUserForId] " + id + " : Profile không tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            User userDetail = userDetailOptional.get();
            List<UserProfile> userProfileList = userProfileRepository.getListAllUserProfile(userDetail.getId());
            //build response
            UserDetailResponse result = new UserDetailResponse();
            result.setId(userDetail.getId());
            result.setName(userDetail.getName());
            result.setPhoneNumber(userDetail.getPhoneNumber());
            result.setEmail(userDetail.getEmail());
            result.setVerifyOTP(userDetail.getVerifyOTP());
            result.setRequestIb(String.valueOf(userDetail.getRequestIb()));
            result.setIsAdmin(userDetail.getIsAdmin());
            result.setLinkAvatar(userDetail.getLinkAvatar());
            result.setCreatedDate(DateUtils.convertTimestampToDate(userDetail.getCreatedDate(), MessageUnit.FORMAT_DATE));
            if (userDetail.getUpdatedDate() != null) {
                result.setUpdatedDate(DateUtils.convertTimestampToDate(userDetail.getUpdatedDate(), MessageUnit.FORMAT_DATE));
            }
            if (!userDetail.getBankAccounts().isEmpty()) {
                List<UserDetailResponse.BankAccount> accounts = new ArrayList<>();
                Set<BankAccount> list = userDetail.getBankAccounts();
                list.stream().forEach(accountBank -> {
                    UserDetailResponse.BankAccount account = new UserDetailResponse.BankAccount();
                    account.setId(String.valueOf(accountBank.getId()));
                    account.setBankName(accountBank.getBankName());
                    account.setAccountName(accountBank.getAccountName());
                    account.setAccountNumber(accountBank.getAccountNumber());
                    account.setTypeBankAccount(accountBank.getTypeBankAccount().getType());
                    account.setAddressDigitalCurrency(accountBank.getAddressDigitalCurrency());
                    account.setNetworkDigitalCurrency(accountBank.getNetworkDigitalCurrency());
                    account.setQrCodeDigital(accountBank.getQrCodeDigital());
                    if (accountBank.getCreatedDate() != null) {
                        account.setCreatedDate(DateUtils.convertTimestampToDate(accountBank.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    if (accountBank.getUpdatedDate() != null) {
                        account.setUpdatedDate(DateUtils.convertTimestampToDate(accountBank.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    accounts.add(account);
                });
                result.setBankAccounts(accounts);
            }
            if (!userDetail.getUserProfile().isEmpty()) {
                List<UserDetailResponse.UserProfile> accounts = new ArrayList<>();
                Set<UserProfile> list = userDetail.getUserProfile();
//                list.stream().forEach(userProfile -> {
                UserDetailResponse.UserProfile userProfile = new UserDetailResponse.UserProfile();
                userProfile.setId(userProfileList.get(0).getId());
                userProfile.setCountry(userProfileList.get(0).getCountry());
                userProfile.setCity(userProfileList.get(0).getCity());
                userProfile.setDistrict(userProfileList.get(0).getDistrict());
                userProfile.setAddress(userProfileList.get(0).getAddress());
                userProfile.setTypeIdentity(userProfileList.get(0).getTypeIdentity().getStatus());
                userProfile.setIdentifyName(userProfileList.get(0).getIdentifyName());
                userProfile.setIdentifyNumber(userProfileList.get(0).getIdentifyNumber());
                userProfile.setIssueDate(userProfileList.get(0).getIssueDate());
                userProfile.setIssuePlace(userProfileList.get(0).getIssuePlace());
                userProfile.setFrontIdentityImage(userProfileList.get(0).getFrontIdentityImage());
                userProfile.setBehideIdentityImage(userProfileList.get(0).getBehideIdentityImage());
                userProfile.setVerifyIdentity(userProfileList.get(0).getVerifyIdentity().getStatus());
                if (userProfileList.get(0).getCreatedDate() != null) {
                    userProfile.setCreatedDate(DateUtils.convertTimestampToDate(userProfileList.get(0).getCreatedDate(), MessageUnit.FORMAT_DATE));
                }
                if (userProfileList.get(0).getUpdatedDate() != null) {
                    userProfile.setUpdatedDate(DateUtils.convertTimestampToDate(userProfileList.get(0).getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }

                result.setUserProfile(userProfile);
            }

            if (!userDetail.getAccountTransactions().isEmpty()) {
                List<UserDetailResponse.TransactionAccount> accounts = new ArrayList<>();
                Set<AccountTransaction> list = userDetail.getAccountTransactions();
                list.stream().forEach(accountTransaction -> {
                    UserDetailResponse.TransactionAccount account = new UserDetailResponse.TransactionAccount();
                    account.setId(accountTransaction.getId());
                    account.setTransactionAccount(accountTransaction.getTransactionAccount());
                    account.setCurrency(String.valueOf(accountTransaction.getCurrency()));
                    account.setBalance(accountTransaction.getBalance());
                    account.setLeverageCode(accountTransaction.getLeverageCode());
                    account.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                    account.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (accountTransaction.getUpdatedDate() != null) {
                        account.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    account.setEquity(accountTransaction.getEquity());
                    account.setMargin(accountTransaction.getMargin());
                    account.setCredit(accountTransaction.getCredit());
                    account.setForWithdrawal(accountTransaction.getForWithdrawal());
                    account.setGroupName(accountTransaction.getGroup().getGroupName());
                    account.setGroupType(String.valueOf(accountTransaction.getGroup().getType()));
                    account.setGroupIcon(accountTransaction.getGroup().getIcon());
                    accounts.add(account);
                });
                result.setTransactionAccounts(accounts);
            }

            return new BaseResponse<>().success(result);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getUserDetailById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<PageResponse> getListTransactionRequest(String type, Integer page, Integer size) {
        List<GetListResponseTransactionRequest> results = new ArrayList<>();
        PageResponse pageResponse = new PageResponse();
        pageResponse.setSize(size);
        pageResponse.setPage(page);
        Pageable pageable = PageRequest.of(page, size);
        List<TransactionRequest> response = new ArrayList<>();
        int count = 0;
        if (TransactionHistoryEnum.DEPOSIT.getType().equals(type.toUpperCase())) {
            response = transactionRequestRepository.getListTransactionRequest(TransactionHistoryEnum.DEPOSIT, TransactionRequestEnum.PENDING, pageable);
            count = transactionRequestRepository.getCountListTransactionRequest(TransactionHistoryEnum.DEPOSIT, TransactionRequestEnum.PENDING);
        } else if (TransactionHistoryEnum.WITHDRAW.getType().equals(type.toUpperCase())) {
            response = transactionRequestRepository.getListTransactionRequest(TransactionHistoryEnum.WITHDRAW, TransactionRequestEnum.PENDING, pageable);
            count = transactionRequestRepository.getCountListTransactionRequest(TransactionHistoryEnum.WITHDRAW, TransactionRequestEnum.PENDING);
        } else if (TransactionRequestEnum.REJECT.getStatus().equals(type.toUpperCase())) {
            response = transactionRequestRepository.getListTransactionRequestByStatus(TransactionRequestEnum.REJECT, pageable);
            count = transactionRequestRepository.getCountListTransactionRequestByStatus(TransactionRequestEnum.REJECT);
        } else {
            pageResponse.setTotal(0);
            log.error("[ERROR] [AdminServiceImp] [getListTransactionRequest]: " + MessageUnit.MESSAGE_VI_NO_DATA);
            return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, pageResponse);
        }

        if (response.isEmpty()) {
            pageResponse.setTotal(0);
            log.error("[ERROR] [AdminServiceImp] [getListTransactionRequest]: " + MessageUnit.MESSAGE_VI_NO_DATA);
            return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, pageResponse);
        }
        try {
            for (TransactionRequest transactionRequest : response) {
                GetListResponseTransactionRequest getListResponseTransactionRequest = new GetListResponseTransactionRequest();
                getListResponseTransactionRequest.setTransactionCode(transactionRequest.getTransactionCode());
                getListResponseTransactionRequest.setAmount(transactionRequest.getAmount());
                getListResponseTransactionRequest.setTransId(transactionRequest.getTransId());
                getListResponseTransactionRequest.setTransactionAccount(accountTransactionRepository.getAccountTransaction(transactionRequest.getTransId()).getTransactionAccount());
                getListResponseTransactionRequest.setExchangeRate(transactionRequest.getExchangeRate());
                getListResponseTransactionRequest.setImageTransfer(transactionRequest.getImageTransfer());
                getListResponseTransactionRequest.setTransactionType(transactionRequest.getTransactionType().getType());
                getListResponseTransactionRequest.setStatus(transactionRequest.getStatus().getStatus());
                getListResponseTransactionRequest.setType(transactionRequest.getType().getType());
                getListResponseTransactionRequest.setExchangeAmount(transactionRequest.getExchangeAmount());
                getListResponseTransactionRequest.setCreatedDate(DateUtils.convertTimestampToDate(transactionRequest.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (transactionRequest.getUpdatedDate() != null) {
                    getListResponseTransactionRequest.setUpdatedDate(DateUtils.convertTimestampToDate(transactionRequest.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                if (transactionRequest.getTransId() != null) {
                    AccountTransaction accountTransaction = accountTransactionRepository.getAccountTransaction(transactionRequest.getTransId());
                    getListResponseTransactionRequest.setTransactionAccount(accountTransaction.getTransactionAccount());
                }
                if (transactionRequest.getBankAccountId() != null) {
                    BankAccount bankAccount = bankAccountRepository.findById(transactionRequest.getBankAccountId()).get();
                    getListResponseTransactionRequest.setAccountName(bankAccount.getAccountName());
                    getListResponseTransactionRequest.setBankName(bankAccount.getBankName());
                    getListResponseTransactionRequest.setAccountNumber(bankAccount.getAccountNumber());
                    getListResponseTransactionRequest.setAddressDigitalCurrency(bankAccount.getAddressDigitalCurrency());
                    getListResponseTransactionRequest.setNetworkDigitalCurrency(bankAccount.getNetworkDigitalCurrency());
                    getListResponseTransactionRequest.setQrCodeDigital(bankAccount.getQrCodeDigital());
                }
                results.add(getListResponseTransactionRequest);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListTransactionRequest]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

        pageResponse.setTotal(count);
        pageResponse.setList(results);

        return new BaseResponse<>().success(pageResponse);
    }

    @Override
    public BaseResponse<?> handlerTransactionRequest(HandlerTransactionRequest request) {
        Optional<TransactionRequest> transactionRequest = transactionRequestRepository.findById(request.getTransactionCode());
        if (!transactionRequest.isPresent()) {
            log.error("[ERROR] [AdminServiceImp] [handlerTransactionRequest]: " + request.getTransactionCode() + " không tồn tại giao dịch này!");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        } else {
//            if(!TransactionRequestEnum.REJECT.getStatus().equals(request.getType().toUpperCase())){
            if (!TransactionRequestEnum.PENDING.equals(transactionRequest.get().getStatus()) && TransactionHistoryEnum.DEPOSIT.equals(transactionRequest.get().getTransactionType())) {
                log.error("[ERROR] [AdminServiceImp] [handlerTransactionRequest]: " + request.getTransactionCode() + " giao dịch đã được xử lý!");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            if (!TransactionRequestEnum.PENDING.equals(transactionRequest.get().getStatus()) && TransactionHistoryEnum.WITHDRAW.equals(transactionRequest.get().getTransactionCode())) {
                log.error("[ERROR] [AdminServiceImp] [handlerTransactionRequest]: " + request.getTransactionCode() + " giao dịch đã được xử lý!");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
        }
        Optional<AccountTransaction> accountTransaction = accountTransactionRepository.findById(transactionRequest.get().getTransId());
        if (!accountTransaction.isPresent()) {
            log.error("[ERROR] [AdminServiceImp] [handlerTransactionRequest]: " + " không tồn tại tài khoản giao dịch!");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
        // Check tài khoản DEMO hay khong
        if (GroupEnum.DEMO.equals(accountTransaction.get().getGroup().getType())) {
            log.error("[ERROR] [AdminServiceImp] [handlerTransactionRequest] " + " : " + "Tài khoản demo không được nạp tiền");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
        try {
            Double beforeAcctTranWithdraw = accountTransaction.get().getBalance();
            Double afterAcctTranBalance = 0d;
            if (TransactionRequestEnum.PENDING.equals(transactionRequest.get().getStatus())) {
                if (TransactionHistoryEnum.DEPOSIT.equals(transactionRequest.get().getTransactionType())) {
                    //Chap nhan giao dich
                    if (TransactionRequestEnum.APPROVE.getStatus().equals(request.getType().toUpperCase())) {
                        afterAcctTranBalance = beforeAcctTranWithdraw + transactionRequest.get().getAmount();
                        accountTransaction.get().setBalance(afterAcctTranBalance);
                        accountTransactionRepository.save(accountTransaction.get());
                        log.info("[INFO] [AdminServiceImp]  [handlerTransactionRequest]: " + "Lưu biến động số dư : chấp nhập giao dịch nạp tiền ");
                        insertTransactionHistory(accountTransaction.get().getId(), transactionRequest.get().getAmount(), beforeAcctTranWithdraw, afterAcctTranBalance, transactionRequest.get().getExchangeRate(), accountTransaction.get().getCurrency().getType(), TransactionHistoryEnum.DEPOSIT.getType(), null);
                        transactionRequest.get().setStatus(TransactionRequestEnum.APPROVE);
                        transactionRequest.get().setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                        transactionRequestRepository.save(transactionRequest.get());

                        // Cập nhật lại trên Redis

                        RedisData redisData = new RedisData(redisService, MessageUnit.TOTAL_BALANCE_REDIS + ":" + accountTransaction.get().getId().toString(), afterAcctTranBalance);
                        redisData.start();
                        return new BaseResponse<>().success();
                    }
                    //Tu choi giao dich
                    if (TransactionRequestEnum.REJECT.getStatus().equals(request.getType().toUpperCase())) {
                        transactionRequest.get().setStatus(TransactionRequestEnum.REJECT);
                        transactionRequest.get().setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                        transactionRequestRepository.save(transactionRequest.get());
                        return new BaseResponse<>().success();
                    }

                }
                if (TransactionHistoryEnum.WITHDRAW.equals(transactionRequest.get().getTransactionType())) {
                    //Chap nhan giao dich
                    if (TransactionRequestEnum.APPROVE.getStatus().equals(request.getType().toUpperCase())) {
                        transactionRequest.get().setStatus(TransactionRequestEnum.APPROVE);
                        transactionRequest.get().setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                        transactionRequestRepository.save(transactionRequest.get());
                        return new BaseResponse<>().success();
                    }
                    //Tu choi giao dich
                    if (TransactionRequestEnum.REJECT.getStatus().equals(request.getType().toUpperCase())) {
                        afterAcctTranBalance = beforeAcctTranWithdraw + transactionRequest.get().getAmount();
                        accountTransaction.get().setBalance(afterAcctTranBalance);
                        accountTransactionRepository.save(accountTransaction.get());
                        log.info("[INFO] [AdminServiceImp] [transferAccountTransaction] [handlerTransactionRequest]: " + "Lưu biến động số dư: Quản trị từ chối tài khoản rút tiền : revert tiền tài khoản " + accountTransaction.get().getTransactionAccount());
                        insertTransactionHistory(accountTransaction.get().getId(), transactionRequest.get().getAmount(), beforeAcctTranWithdraw, afterAcctTranBalance, transactionRequest.get().getExchangeRate(), accountTransaction.get().getCurrency().getType(), TransactionHistoryEnum.WITHDRAW.getType(), "Từ chối tài khoản rút tiền : revert tiền tài khoản " + accountTransaction.get().getTransactionAccount());
                        transactionRequest.get().setStatus(TransactionRequestEnum.REJECT);
                        transactionRequest.get().setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                        transactionRequestRepository.save(transactionRequest.get());
                        // Cập nhật lại trên Redis

                        RedisData redisData = new RedisData(redisService, MessageUnit.TOTAL_BALANCE_REDIS + ":" + accountTransaction.get().getId().toString(), afterAcctTranBalance);
                        redisData.start();

                        return new BaseResponse<>().success();
                    }

                }
            }
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [handlerTransactionRequest]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<?> getDetailTransactionRequestById(String transactionCode) {
        try {
            TransactionRequest transactionRequest = transactionRequestRepository.getDetailTransactionRequestById(transactionCode);
            if (Objects.nonNull(transactionRequest)) {
                log.info("[INFO] [AdminServiceImp] [getDetailTransactionRequestById] : Lấy thông tin thành công!!");

                GetListResponseTransactionRequest getListResponseTransactionRequest = new GetListResponseTransactionRequest();
                getListResponseTransactionRequest.setTransactionCode(transactionRequest.getTransactionCode());
                getListResponseTransactionRequest.setAmount(transactionRequest.getAmount());
                getListResponseTransactionRequest.setTransId(transactionRequest.getTransId());
                getListResponseTransactionRequest.setTransactionAccount(accountTransactionRepository.getAccountTransaction(transactionRequest.getTransId()).getTransactionAccount());
                getListResponseTransactionRequest.setExchangeRate(transactionRequest.getExchangeRate());
                getListResponseTransactionRequest.setImageTransfer(transactionRequest.getImageTransfer());
                getListResponseTransactionRequest.setTransactionType(transactionRequest.getTransactionType().getType());
                getListResponseTransactionRequest.setStatus(transactionRequest.getStatus().getStatus());
                getListResponseTransactionRequest.setType(transactionRequest.getType().getType());
                getListResponseTransactionRequest.setExchangeAmount(transactionRequest.getExchangeAmount());
                getListResponseTransactionRequest.setCreatedDate(DateUtils.convertTimestampToDate(transactionRequest.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (transactionRequest.getUpdatedDate() != null) {
                    getListResponseTransactionRequest.setUpdatedDate(DateUtils.convertTimestampToDate(transactionRequest.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                if (transactionRequest.getBankAccountId() != null) {
                    BankAccount bankAccount = bankAccountRepository.findById(transactionRequest.getBankAccountId()).get();
                    getListResponseTransactionRequest.setAccountName(bankAccount.getAccountName());
                    getListResponseTransactionRequest.setBankName(bankAccount.getBankName());
                    getListResponseTransactionRequest.setAccountNumber(bankAccount.getAccountNumber());
                    getListResponseTransactionRequest.setAddressDigitalCurrency(bankAccount.getAddressDigitalCurrency());
                    getListResponseTransactionRequest.setNetworkDigitalCurrency(bankAccount.getNetworkDigitalCurrency());
                    getListResponseTransactionRequest.setQrCodeDigital(bankAccount.getQrCodeDigital());
                }
                return new BaseResponse<>().success(getListResponseTransactionRequest);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getDetailTransactionRequestById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getDetailTransactionRequestById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getBankAccountAdminById(UUID id) {
        try {
            BankAccountAdmin bankAccountAdmin = bankAccountAdminRepository.getBankAccountAdminId(id);
            BankAccountAdminResponse bankAccountAdminResponse = new BankAccountAdminResponse();

            if (Objects.nonNull(bankAccountAdmin)) {
                bankAccountAdminResponse.setId(bankAccountAdmin.getId());
                bankAccountAdminResponse.setBankAccount(bankAccountAdmin.getBankAccount());
                bankAccountAdminResponse.setBankName(bankAccountAdmin.getBankName());
                bankAccountAdminResponse.setBankAddress(bankAccountAdmin.getBankAddress());
                bankAccountAdminResponse.setBankCardImage(bankAccountAdmin.getBankCardImage());
                bankAccountAdminResponse.setDigitalCurrency(bankAccountAdmin.getDigitalCurrency());
                bankAccountAdminResponse.setTypeBankAccountAdmin(bankAccountAdmin.getTypeBankAccountAdmin().getType());
                bankAccountAdminResponse.setAddressDigitalCurrency(bankAccountAdmin.getAddressDigitalCurrency());
                bankAccountAdminResponse.setQrCodeDigitalCurrency(bankAccountAdmin.getQrCodeDigitalCurrency());
                bankAccountAdminResponse.setAccountNumber(bankAccountAdmin.getAccountNumber());
                bankAccountAdminResponse.setPrimaryAccount(bankAccountAdmin.getPrimaryAccount());
                bankAccountAdminResponse.setCreatedDate(DateUtils.convertTimestampToDate(bankAccountAdmin.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (bankAccountAdmin.getUpdatedDate() != null) {
                    bankAccountAdminResponse.setUpdatedDate(DateUtils.convertTimestampToDate(bankAccountAdmin.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                log.info("[INFO] [AdminServiceImp] [getBankAccountAdminById] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(bankAccountAdminResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getBankAccountAdminById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getBankAccountAdminById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getAccountTransactionById(UUID id) {
        try {
            Optional<AccountTransaction> accountTransactions = accountTransactionRepository.findById(id);

            if (accountTransactions.isPresent()) {
                AccountTransactionDetailResponse accountTransactionDetailResponse = new AccountTransactionDetailResponse();
                accountTransactionDetailResponse.setId(accountTransactions.get().getId());
                accountTransactionDetailResponse.setTransactionAccount(accountTransactions.get().getTransactionAccount());
                accountTransactionDetailResponse.setCurrency(accountTransactions.get().getCurrency().getType());
                accountTransactionDetailResponse.setBalance(accountTransactions.get().getBalance());
                accountTransactionDetailResponse.setLeverageCode(accountTransactions.get().getLeverageCode());
                accountTransactionDetailResponse.setRequestMaster(accountTransactions.get().getRequestMaster().getType());
//                accountTransactionDetailResponse.setEquity(accountTransactions.get().getEquity());
//                accountTransactionDetailResponse.setMargin(accountTransactions.get().getMargin());
//                accountTransactionDetailResponse.setCredit(accountTransactions.get().getCredit());
//                accountTransactionDetailResponse.setForWithdrawal(accountTransactions.get().getForWithdrawal());

                accountTransactionDetailResponse.setUserId(accountTransactions.get().getUser().getId());
                accountTransactionDetailResponse.setName(accountTransactions.get().getUser().getName());
                accountTransactionDetailResponse.setEmail(accountTransactions.get().getUser().getEmail());
                accountTransactionDetailResponse.setLinkAvatar(accountTransactions.get().getUser().getLinkAvatar());
                accountTransactionDetailResponse.setCreatedDate(DateUtils.convertTimestampToDate(accountTransactions.get().getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (accountTransactions.get().getUpdatedDate() != null) {
                    accountTransactionDetailResponse.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransactions.get().getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                // lấy các thông tin trên Redis
                if (redisService.containKey(MessageUnit.TOTAL_BALANCE_REDIS + ":" + String.valueOf(accountTransactions.get().getId()))) {
                    TotalBalance totalBalance = redisService.getBalanceAccountTransaction(MessageUnit.TOTAL_BALANCE_REDIS + ":" + String.valueOf(accountTransactions.get().getId()));
                    accountTransactionDetailResponse.setMargin(totalBalance.getMargin());
                    accountTransactionDetailResponse.setEquity(totalBalance.getEquity());
                    accountTransactionDetailResponse.setCredit(totalBalance.getCredit());
                    accountTransactionDetailResponse.setForWithdrawal(totalBalance.getFreeFunds());
                    accountTransactionDetailResponse.setFreeFunds(totalBalance.getFreeFunds());
                    accountTransactionDetailResponse.setMarginLevel(totalBalance.getMarginLevel());
                    accountTransactionDetailResponse.setProfit(totalBalance.getProfit());
                }
                //Truy van group
                Optional<Group> groupOptional = groupRepository.findById(accountTransactions.get().getGroup().getId());
                if (groupOptional.isPresent()) {
                    accountTransactionDetailResponse.setType(groupOptional.get().getType().getStatus());
                }
                log.info("[INFO] [AdminServiceImp] [getAccountTransactionById] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(accountTransactionDetailResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getAccountTransactionById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getAccountTransactionById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getCurrencyByAdmin(UUID id) {
        try {
            CurrencyAdmin currencyAdmin = currencyAdminRepository.getCurrencyAdminId(id);
            if (Objects.nonNull(currencyAdmin)) {
                CurrencyAdminResponse currencyAdminResponse = new CurrencyAdminResponse();
                currencyAdminResponse.setId(currencyAdmin.getId());
                currencyAdminResponse.setCurrency(currencyAdmin.getCurrency());
                currencyAdminResponse.setAmount(currencyAdmin.getAmount());
                currencyAdminResponse.setDescription(currencyAdmin.getDescription());
                currencyAdminResponse.setCreatedDate(DateUtils.convertTimestampToDate(currencyAdmin.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (currencyAdmin.getUpdatedDate() != null) {
                    currencyAdminResponse.setUpdatedDate(DateUtils.convertTimestampToDate(currencyAdmin.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                log.info("[INFO] [AdminServiceImp] [getCurrencyByAdmin] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(currencyAdminResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getCurrencyByAdmin]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getCurrencyByAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> lockAccount(LockAccountRequest request) {
        try {
            User isCheckUserExits = userRepository.findByEmail(request.getEmail());
            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AdminServiceImp] [lockAccount] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT);
                return new BaseResponse<>().error(MessageUnit.USER_FORGOT, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_FORGOT, null);
            }
            if (AccountLockEnum.OPEN.getType().equals(request.getType().toUpperCase()) && AccountLockEnum.LOCK.equals(isCheckUserExits.getStatus())) {
                isCheckUserExits.setStatus(AccountLockEnum.OPEN);
                isCheckUserExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                userRepository.save(isCheckUserExits);
                return new BaseResponse<>().success();
            } else if (AccountLockEnum.LOCK.getType().equals(request.getType().toUpperCase()) && AccountLockEnum.OPEN.equals(isCheckUserExits.getStatus())) {
                isCheckUserExits.setStatus(AccountLockEnum.LOCK);
                isCheckUserExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                userRepository.save(isCheckUserExits);
                return new BaseResponse<>().success();
            }
            log.warn("[WARN] [AdminServiceImp] [lockAccount] : Tài khoản đang  trạng thái: " + isCheckUserExits.getStatus().getType().toLowerCase());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [lockAccount]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<?> getListSymbolSearchByNameAdmin(String symbol) {
        String convert = "'" + symbol + "'";
        try {
            String sql = "SELECT search_symbols_without_group(" + convert + ")";
            String listSymbol = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

            Gson json = new Gson();
            Object convertJSON = json.fromJson(listSymbol, Object.class);

            if (Objects.isNull(convertJSON)) {
                log.error("[ERROR] [AdminServiceImp] [getListSymbolSearchByNameAdmin]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {

            log.error("[ERROR] [AdminServiceImp] [getListSymbolSearchByNameAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> createCustomerByAdmin(UserRegisterRequest request) {
        //validate request
        if (!ValidateRequest.validateEmail(request.getEmail())) {
            log.error("[ERROR] [AdminServiceImp] [createCustomerByAdmin] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
//        if (ValidateRequest.validatePhone(request.getPhone())) {
//            log.error("[ERROR] [AdminServiceImp] [createCustomerByAdmin] " + request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
//            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
//        }
        if (!ValidateRequest.isNotEmpty(request.getUserName())) {
            log.error("[ERROR] [AdminServiceImp] [createCustomerByAdmin] " + "Username: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên đăng nhập : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Username : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getPassword())) {
            log.error("[ERROR] [AdminServiceImp] [createCustomerByAdmin] " + "Password: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mật khẩu : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Password: " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.error("[ERROR] [AdminServiceImp] [createCustomerByAdmin] " + request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS);
            return new BaseResponse<>().error(MessageUnit.NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_EN_NO_MATCHING_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getRequestIb())) {
            log.error("[ERROR] [AdminServiceImp] [createCustomerByAdmin] " + "Request ib: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Yêu cầu Ib : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Username : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        //Check xem user đã tồn tại chưa?
        User isCheckUserExits = userRepository.findByEmail(request.getEmail().trim());
        if (Objects.nonNull(isCheckUserExits)) {
            log.error("[ERROR] [AdminServiceImp] [createCustomerByAdmin] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
            return new BaseResponse<>().error(MessageUnit.USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
        }
        try {
            User user = new User();
            user.setEmail(request.getEmail());
            user.setName(request.getUserName());
            user.setPhoneNumber(request.getPhone());
            user.setPassword(request.getPassword());
            user.setIsAdmin(0);
            if (IbRequestEnum.INIT.getType().equals(request.getRequestIb().toUpperCase())) {
                user.setRequestIb(IbRequestEnum.INIT);
            } else {
                user.setRequestIb(IbRequestEnum.SUCCESS);
            }
            user.setStatus(AccountLockEnum.OPEN);
            user.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            user.setVerifyOTP(new Timestamp(System.currentTimeMillis()));
            userRepository.save(user);

            return new BaseResponse<>().success(user);
        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListCustomer(Integer page, Integer size) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(userRepository.countListUser());
            pageResponse.setSize(size);
            pageResponse.setPage(page);
            Pageable pageable = PageRequest.of(page, size);
            List<User> userList = userRepository.getListCustomerDetail(pageable);

            List<GetListEkycResponse> getListEkycResponses = new ArrayList<>();

            if (!userList.isEmpty()) {
                for (User user : userList) {
                    GetListEkycResponse userEkyc = new GetListEkycResponse();
                    userEkyc.setId(user.getId());
                    userEkyc.setUserIb(user.getUserIb());
                    userEkyc.setName(user.getName());
                    userEkyc.setEmail(user.getEmail());
                    userEkyc.setPhoneNumber(user.getPhoneNumber());
                    if (user.getVerifyOTP() != null) {
                        userEkyc.setVerifyOTP(DateUtils.convertTimestampToDate(user.getVerifyOTP(), MessageUnit.FORMAT_DATE));
                    }

                    userEkyc.setRequestIb(String.valueOf(user.getRequestIb()));
                    userEkyc.setIsAdmin(user.getIsAdmin());
                    userEkyc.setLinkAvatar(user.getLinkAvatar());
                    userEkyc.setCreatedDate(DateUtils.convertTimestampToDate(user.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (user.getUpdatedDate() != null) {
                        userEkyc.setUpdatedDate(DateUtils.convertTimestampToDate(user.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    userEkyc.setStatus(String.valueOf(user.getStatus()));

                    if (!user.getUserProfile().isEmpty()) {
                        Set<UserProfile> list = user.getUserProfile().stream().filter(u -> UserProfilEnum.PENDING.equals(u.getVerifyIdentity())).collect(Collectors.toSet());
                        Set<UserDetailResponse.UserProfile> userProfiles = new HashSet<>();
                        list.stream().forEach(userProfile1 -> {
                            UserDetailResponse.UserProfile userProfile = new UserDetailResponse.UserProfile();
                            userProfile.setId(userProfile1.getId());
                            userProfile.setCountry(userProfile1.getCountry());
                            userProfile.setCity(userProfile1.getCity());
                            userProfile.setDistrict(userProfile1.getDistrict());
                            userProfile.setAddress(userProfile1.getAddress());
                            userProfile.setTypeIdentity(userProfile1.getTypeIdentity().getStatus());
                            userProfile.setIdentifyName(userProfile1.getIdentifyName());
                            userProfile.setIdentifyNumber(userProfile1.getIdentifyNumber());
                            userProfile.setIssueDate(userProfile1.getIssueDate());
                            userProfile.setIssuePlace(userProfile1.getIssuePlace());
                            userProfile.setFrontIdentityImage(userProfile1.getFrontIdentityImage());
                            userProfile.setBehideIdentityImage(userProfile1.getBehideIdentityImage());
                            userProfile.setVerifyIdentity(userProfile1.getVerifyIdentity().getStatus());
                            if (userProfile1.getCreatedDate() != null) {
                                userProfile.setCreatedDate(DateUtils.convertTimestampToDate(userProfile1.getCreatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            if (userProfile1.getUpdatedDate() != null) {
                                userProfile.setUpdatedDate(DateUtils.convertTimestampToDate(userProfile1.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            userProfiles.add(userProfile);
                        });
                        userEkyc.setUserProfiles(userProfiles);
                    }
                    if (!user.getBankAccounts().isEmpty()) {
                        List<UserDetailResponse.BankAccount> accounts = new ArrayList<>();
                        Set<BankAccount> list = user.getBankAccounts();
                        list.stream().forEach(accountBank -> {
                            UserDetailResponse.BankAccount account = new UserDetailResponse.BankAccount();
                            account.setId(String.valueOf(accountBank.getId()));
                            account.setBankName(accountBank.getBankName());
                            account.setAccountName(accountBank.getAccountName());
                            account.setAccountNumber(accountBank.getAccountNumber());
                            account.setTypeBankAccount(accountBank.getTypeBankAccount().getType());
                            account.setAddressDigitalCurrency(accountBank.getAddressDigitalCurrency());
                            account.setNetworkDigitalCurrency(accountBank.getNetworkDigitalCurrency());
                            account.setQrCodeDigital(accountBank.getQrCodeDigital());
                            if (accountBank.getCreatedDate() != null) {
                                account.setCreatedDate(DateUtils.convertTimestampToDate(accountBank.getCreatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            if (accountBank.getUpdatedDate() != null) {

                                account.setUpdatedDate(DateUtils.convertTimestampToDate(accountBank.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                            }

                            accounts.add(account);
                        });
                        userEkyc.setBankAccounts(accounts);
                    }
                    if (!user.getAccountTransactions().isEmpty()) {
                        List<UserDetailResponse.TransactionAccount> accounts = new ArrayList<>();
                        Set<AccountTransaction> list = user.getAccountTransactions();
                        list.stream().forEach(accountTransaction -> {
                            UserDetailResponse.TransactionAccount account = new UserDetailResponse.TransactionAccount();
                            account.setId(accountTransaction.getId());
                            account.setTransactionAccount(accountTransaction.getTransactionAccount());
                            account.setCurrency(String.valueOf(accountTransaction.getCurrency()));
                            account.setBalance(accountTransaction.getBalance());
                            account.setLeverageCode(accountTransaction.getLeverageCode());
                            account.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                            if (accountTransaction.getCreatedDate() != null) {
                                account.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            if (accountTransaction.getUpdatedDate() != null) {
                                account.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                            }
                            account.setEquity(accountTransaction.getEquity());
                            account.setMargin(accountTransaction.getMargin());
                            account.setCredit(accountTransaction.getCredit());
                            account.setForWithdrawal(accountTransaction.getForWithdrawal());
                            account.setGroupName(accountTransaction.getGroup().getGroupName());
                            account.setGroupType(String.valueOf(accountTransaction.getGroup().getType()));
                            account.setGroupIcon(accountTransaction.getGroup().getIcon());
                            accounts.add(account);
                        });
                        userEkyc.setTransactionAccounts(accounts);
                    }
                    getListEkycResponses.add(userEkyc);
                }
                pageResponse.setList(getListEkycResponses);
                log.info("[INFO] [AdminServiceImp] [getListUserEKYC] : Lấy danh sách thành công danh sách tài khoản!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListCustomer]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListCustomer]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    @Override
    public BaseResponse<?> editCustomer(CustomerRequest request) {
        //Get User
        User userUpdate = userRepository.findByEmail(request.getEmail());

        //validate
        if (!ValidateRequest.isNotEmpty(request.getCountry())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "Country : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Quốc gia : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Country : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!ValidateRequest.isNotEmpty(request.getCity())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "City : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Thành phố : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "City : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!ValidateRequest.isNotEmpty(request.getDistrict())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "District: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Vùng : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "State : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getAddress())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "Address : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Địa chỉ : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Address : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIdentifyNumber())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "Identity Number : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Số GTTT : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Identity Number : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIssuePlace())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "Issue Place : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Nơi cấp : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Issue Place : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIssueDate().toString())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "Issue Date : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Ngày cấp : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Issue Date : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getBehideIdentityImage()) || !ValidateRequest.isNotEmpty(request.getFrontIdentityImage())) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer] " + "Image Identify : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Ảnh GTTT: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Image Identify : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }


        if (!request.getName().isEmpty()) {
            log.info("[INFO] [AdminServiceImp] [editCustomer] : Profile update name");
            userUpdate.setName(request.getName());
        }
        if (!request.getPhone().isEmpty()) {
            log.info("[INFO] [AdminServiceImp] [editCustomer] : Profile update phone");
            userUpdate.setPhoneNumber(request.getPhone());
        }
        try {
            if (!request.getName().isEmpty() || !request.getName().isEmpty()) {
                log.info("[INFO] [AdminServiceImp] [editCustomer] : save basic info");
                userRepository.saveAndFlush(userUpdate);
            }
            //Nếu danh sách có giấy tờ tùy thân đã được xác nhận thì chuyển hết trạng thái về older
            UserProfile userProfileApprove = userProfileRepository.getUserProfile(userUpdate.getId(), UserProfilEnum.APPROVE);
            if (Objects.nonNull(userProfileApprove)) {
                log.info("[INFO] [AdminServiceImp] [editCustomer] : update GTTT from APPROVE to OLDER !!");
                userProfileApprove.setVerifyIdentity(UserProfilEnum.OLDER);
                userProfileApprove.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                userProfileRepository.save(userProfileApprove);
            }

            UserProfile userProfile = new UserProfile();
            userProfile.setUser(userUpdate);
            userProfile.setCountry(request.getCountry());
            userProfile.setCity(request.getCity());
            userProfile.setDistrict(request.getDistrict());
            userProfile.setAddress(request.getAddress());
            userProfile.setTypeIdentity(UserProfilEnum.CCCD);
            userProfile.setIdentifyNumber(request.getIdentifyNumber());
            userProfile.setIdentifyName(request.getIdentifyName());
            userProfile.setIssueDate(request.getIssueDate());
            userProfile.setIssuePlace(request.getIssuePlace());
            userProfile.setBehideIdentityImage(request.getBehideIdentityImage());
            userProfile.setFrontIdentityImage(request.getFrontIdentityImage());
            userProfile.setVerifyIdentity(UserProfilEnum.APPROVE);
            userProfile.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            userProfile.setUpdatedDate(new Timestamp(System.currentTimeMillis()));

            userProfileRepository.saveAndFlush(userProfile);
            log.info("[INFO] [AdminServiceImp] [editCustomer] : updated success!! " + userUpdate.getEmail());
            //Add Thông tin bank
            List<BankAccount> listBankAcct = new ArrayList<>();

            if (!request.getBankAccountLists().isEmpty()) {
                request.getBankAccountLists().forEach(bankAcct -> {
                    BankAccount bankAccount = new BankAccount();
                    bankAccount.setAccountNumber(bankAcct.getAccountNumber());
                    bankAccount.setBankName(bankAcct.getBankName());
                    bankAccount.setAccountName(bankAcct.getAccountName());
                    bankAccount.setTypeBankAccount(BankAccountEnum.BANK);
                    bankAccount.setCreatedDate(new Timestamp(System.currentTimeMillis()));
                    bankAccount.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                    if (!bankAcct.getId().isEmpty()) {
                        bankAccount.setId(UUID.fromString(bankAcct.getId()));
                    }
                    listBankAcct.add(bankAccount);
                });
            }
            if (!request.getUsdtAccountLists().isEmpty()) {
                request.getUsdtAccountLists().forEach(bankAcct -> {
                    BankAccount bankAccount = new BankAccount();
                    bankAccount.setAddressDigitalCurrency(bankAcct.getAddressDigitalCurrency());
                    bankAccount.setNetworkDigitalCurrency(bankAcct.getNetworkDigitalCurrency());
                    bankAccount.setQrCodeDigital(bankAcct.getQrCodeDigital());
                    bankAccount.setTypeBankAccount(BankAccountEnum.USDT);
                    bankAccount.setCreatedDate(new Timestamp(System.currentTimeMillis()));
                    bankAccount.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                    if (!bankAcct.getId().isEmpty()) {
                        bankAccount.setId(UUID.fromString(bankAcct.getId()));
                    }
                    listBankAcct.add(bankAccount);
                });
            }
            if (!listBankAcct.isEmpty()) {
                listBankAcct.forEach(bankAccount -> bankAccount.setUser(userUpdate));
                bankAccountRepository.saveAllAndFlush(listBankAcct);
                log.info("[INFO] [AdminServiceImp] [editCustomer] :bankAccount updated !! ");
            }
            UserProfile result = userProfileRepository.getUserProfile(userUpdate.getId(), UserProfilEnum.PENDING);
            Set<UserProfile> userProfiles = new HashSet<>();
            userProfiles.add(result);
            userUpdate.setUserProfile(userProfiles);
            return new BaseResponse<>().success(userUpdate);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [editCustomer]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListRequestMasterPaging(Integer page, Integer size) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(accountTransactionRepository.countRequestMaster());
            pageResponse.setSize(size);
            pageResponse.setPage(page);

            Pageable pageable = PageRequest.of(page, size);
//            List<AccountTransaction> listAccountTransactionsRequestMaster = accountTransactionRepository.getListAccountRequestMaster(pageable);
            List<AccountTransaction> listRequestDetail = accountTransactionRepository.getListDetailRequest();

            if (!listRequestDetail.isEmpty()) {
                List<MasterRequestResponse> masterRequestResponses = new ArrayList<>();
                for (AccountTransaction accountTransaction : listRequestDetail) {
                    MasterRequestResponse masterRequestResponse = new MasterRequestResponse();
                    masterRequestResponse.setId(accountTransaction.getId());
                    masterRequestResponse.setUser(String.valueOf(accountTransaction.getUser().getId()));
                    masterRequestResponse.setTransactionAccount(accountTransaction.getTransactionAccount());
                    masterRequestResponse.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                    masterRequestResponse.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (accountTransaction.getUpdatedDate() != null) {
                        masterRequestResponse.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }

                    masterRequestResponse.setName(accountTransaction.getUser().getName());
                    masterRequestResponse.setEmail(accountTransaction.getUser().getEmail());
                    masterRequestResponse.setLinkAvatar(accountTransaction.getUser().getLinkAvatar());
                    masterRequestResponses.add(masterRequestResponse);
                }


                pageResponse.setList(masterRequestResponses);
                log.info("[INFO] [AdminServiceImp] [getListRequestMasterPaging] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListRequestMasterPaging]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListRequestMasterPaging]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getRequestMasterByAdmin(UUID id) {
        try {
            AccountTransaction accountTransaction = accountTransactionRepository.getAccountRequest(id);
            if (Objects.nonNull(accountTransaction)) {
                MasterRequestResponse masterRequestResponse = new MasterRequestResponse();
                masterRequestResponse.setId(accountTransaction.getId());
                masterRequestResponse.setUser(String.valueOf(accountTransaction.getUser().getId()));
                masterRequestResponse.setTransactionAccount(accountTransaction.getTransactionAccount());
                masterRequestResponse.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                masterRequestResponse.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (accountTransaction.getUpdatedDate() != null) {
                    masterRequestResponse.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }

                masterRequestResponse.setName(accountTransaction.getUser().getName());
                masterRequestResponse.setEmail(accountTransaction.getUser().getEmail());
                masterRequestResponse.setLinkAvatar(accountTransaction.getUser().getLinkAvatar());

                log.info("[INFO] [AdminServiceImp] [getRequestMasterByAdmin] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(masterRequestResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getRequestMasterByAdmin]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getRequestMasterByAdmin]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListAccountTransaction(Integer page, Integer size) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(accountTransactionRepository.countAccountTransactionById());
            pageResponse.setSize(size);
            pageResponse.setPage(page);
            Pageable pageable = PageRequest.of(page, size);

            List<AccountTransactionResponse> accountTransactionResponseList = new ArrayList<>();
            List<AccountTransaction> listTransaction = accountTransactionRepository.getAccountListTransaction(pageable);


            if (!listTransaction.isEmpty()) {
                for (AccountTransaction accountTransaction : listTransaction) {
                    AccountTransactionResponse accountTransactionResponse = new AccountTransactionResponse();
                    accountTransactionResponse.setId(accountTransaction.getId());
                    accountTransactionResponse.setUserId(accountTransaction.getUser().getId());
                    accountTransactionResponse.setTransactionAccount(accountTransaction.getTransactionAccount());
                    accountTransactionResponse.setCurrency(String.valueOf(accountTransaction.getCurrency()));
                    accountTransactionResponse.setBalance(accountTransaction.getBalance());
                    accountTransactionResponse.setLeverageCode(String.valueOf(accountTransaction.getLeverageCode()));
                    accountTransactionResponse.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                    accountTransactionResponse.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                    accountTransactionResponse.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (accountTransaction.getUpdatedDate() != null) {
                        accountTransactionResponse.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    accountTransactionResponse.setEquity(accountTransaction.getEquity());
                    accountTransactionResponse.setMargin(accountTransaction.getMargin());
                    accountTransactionResponse.setCredit(accountTransaction.getCredit());
                    accountTransactionResponse.setForWithdrawal(accountTransaction.getForWithdrawal());
                    accountTransactionResponse.setEmail(accountTransaction.getUser().getEmail());
                    accountTransactionResponse.setName(accountTransaction.getUser().getName());
                    accountTransactionResponse.setGroupName(accountTransaction.getGroup().getGroupName());
                    accountTransactionResponse.setGroupType(accountTransaction.getGroup().getType().getStatus());
                    accountTransactionResponse.setGroupIcon(accountTransaction.getGroup().getIcon());

                    accountTransactionResponseList.add(accountTransactionResponse);
                }
                ;
                pageResponse.setList(accountTransactionResponseList);
                log.info("[INFO] [AdminServiceImp] [getListAccountTransaction] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListAccountTransaction]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListAccountTransaction]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> searchCustomerByEmail(String requestEmail) {
        String email = "'" + requestEmail + "'";
        try {
            String sql = "SELECT search_user_by_email(" + email + ")";
            String listUser = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

            Gson json = new Gson();
            Object convertJSON = json.fromJson(listUser, Object.class);

            if (Objects.isNull(convertJSON)) {
                log.error("[ERROR] [AdminServiceImp] [searchCustomerByEmail]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {

            log.error("[ERROR] [AdminServiceImp] [searchCustomerByEmail]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getGroupSymbolById(UUID id) {
        try {
            GroupSymbol groupSymbol = groupSymbolRepository.getGroupSymbolByGroupSymbolId(id);
            if (Objects.nonNull(groupSymbol)) {
                GroupSymbolResponse groupSymbolResponse = new GroupSymbolResponse();
                groupSymbolResponse.setId(groupSymbol.getId());
                groupSymbolResponse.setGroupSymbol(groupSymbol.getGroupSymbol());
                groupSymbolResponse.setDescription(groupSymbol.getDescription());
                groupSymbolResponse.setSpreadMin(groupSymbol.getSpreadMin());
                groupSymbolResponse.setSpreadMax(groupSymbol.getSpreadMax());
                groupSymbolResponse.setCreatedDate(DateUtils.convertTimestampToDate(groupSymbol.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (groupSymbol.getUpdatedDate() != null) {
                    groupSymbolResponse.setUpdatedDate(DateUtils.convertTimestampToDate(groupSymbol.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                groupSymbolResponse.setGroupMapSymbolSet(groupSymbol.getGroupMapSymbolSet());

                log.info("[INFO] [AdminServiceImp] [getGroupSymbolById] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(groupSymbolResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getGroupSymbolById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getGroupSymbolById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListGroupSymbol(Integer page, Integer size) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(groupSymbolRepository.countListSymbolGroup());
            pageResponse.setSize(size);
            pageResponse.setPage(page);

            Pageable pageable = PageRequest.of(page, size);
            List<GroupSymbol> listGroupSymbols = groupSymbolRepository.getListGroupSymbol(pageable);

            if (!listGroupSymbols.isEmpty()) {
                List<GroupSymbolResponse> groupSymbolResponses = new ArrayList<>();
                for (GroupSymbol groupSymbol : listGroupSymbols) {
                    GroupSymbolResponse groupSymbolResponse = new GroupSymbolResponse();
                    groupSymbolResponse.setId(groupSymbol.getId());
                    groupSymbolResponse.setGroupSymbol(String.valueOf(groupSymbol.getGroupSymbol()));
                    groupSymbolResponse.setDescription(groupSymbol.getDescription());
                    groupSymbolResponse.setSpreadMin(groupSymbol.getSpreadMin());
                    groupSymbolResponse.setSpreadMax(groupSymbol.getSpreadMax());

                    groupSymbolResponse.setCreatedDate(DateUtils.convertTimestampToDate(groupSymbol.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (groupSymbol.getUpdatedDate() != null) {
                        groupSymbolResponse.setUpdatedDate(DateUtils.convertTimestampToDate(groupSymbol.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    groupSymbolResponse.setGroupMapSymbolSet(groupSymbol.getGroupMapSymbolSet());
                    groupSymbolResponses.add(groupSymbolResponse);
                }

                pageResponse.setList(groupSymbolResponses);
                log.info("[INFO] [AdminServiceImp] [getListGroupSymbol] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListGroupSymbol]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListGroupSymbol]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> addAccountTransactionById(AccountTransactionRequest request) {
        try {
            // Check user ton tai trong db khong
            Optional<User> isCheckUserExits = userRepository.findById(request.getUserId());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [AdminServiceImp] [addAccountTransactionById] " + request.getUserId() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, " : " + MessageUnit.MESSAGE_VI_USER_EXITS, " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            // Check group ton tai trong db khong
            Optional<Group> groupOptional = groupRepository.findById(UUID.fromString(request.getGroupId()));
            if (!groupOptional.isPresent()) {
                log.error("[ERROR] [AdminServiceImp] [addAccountTransactionById] " + request.getGroupId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS);
                return new BaseResponse<>().error(MessageUnit.GROUP_NO_EXITS, request.getGroupId() + " : " + MessageUnit.MESSAGE_VI_GROUP_NO_EXITS, request.getGroupId() + " : " + MessageUnit.MESSAGE_EN_GROUP_NO_EXITS, null);
            }
            UUID transactionId = UUID.randomUUID();
            String transactionNumber = getRandomTransactionName();
            AccountTransaction accountTransaction = new AccountTransaction();
            accountTransaction.setId(transactionId);
            accountTransaction.setUser(isCheckUserExits.get());
            accountTransaction.setTransactionAccount(transactionNumber);
            accountTransaction.setGroup(groupOptional.get());
            accountTransaction.setCurrency(AccountTransactionEnum.USD);
            accountTransaction.setBalance(Double.valueOf(groupOptional.get().getInitialDeposit()));
            accountTransaction.setLeverageCode(MessageUnit.LEVERAGE_CODE_DEFAULT);
            accountTransaction.setRequestMaster(RequestMasterEnum.INIT);
            accountTransaction.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            if (Double.parseDouble(groupOptional.get().getInitialDeposit()) > 0.0) {
                Double amount = Double.parseDouble(groupOptional.get().getInitialDeposit());
                log.info("[INFO] [AdminServiceImp] [addAccountTransactionById]: deposit in account transaction : " + transactionNumber);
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
            //  totalBalance.setVolume(0.0);
            log.info("[INFO] [AdminServiceImp] [AdminServiceImp]: Khởi tạo tài khoản ví lên redis: " + totalBalance.toString());
            redisService.setValue(MessageUnit.TOTAL_BALANCE_REDIS + ":" + String.valueOf(transactionId), totalBalance.toString());
            return new BaseResponse<>().success(accountTransaction);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [addAccountTransactionById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListBankAccountAdminPaging(String type, Integer page, Integer size) {
        PageResponse pageResponse = new PageResponse();
        pageResponse.setSize(size);
        pageResponse.setPage(page);
        Pageable pageable = PageRequest.of(page, size);

        List<BankAccountAdmin> bankAccountAdminList = new ArrayList<>();
        int count = 0;
        if (BankAccountAdminEnum.BANK.getType().equals(type.toUpperCase())) {
            bankAccountAdminList = bankAccountAdminRepository.getListBankAdmin(pageable);
            count = bankAccountAdminRepository.countListBankAdmin();
        }
        if (BankAccountAdminEnum.USDT.getType().equals(type.toUpperCase())) {
            bankAccountAdminList = bankAccountAdminRepository.getListUsdtAdmin(pageable);
            count = bankAccountAdminRepository.countListUsdtAdmin();
        }
        pageResponse.setTotal(count);

        if (!bankAccountAdminList.isEmpty()) {
            List<BankAccountAdminResponse> bankAccountAdminResponses = new ArrayList<>();
            if (!bankAccountAdminList.isEmpty()) {
                for (BankAccountAdmin bankAccountAdmin : bankAccountAdminList) {
                    BankAccountAdminResponse bankAccountAdminResponse = new BankAccountAdminResponse();
                    bankAccountAdminResponse.setId(bankAccountAdmin.getId());
                    bankAccountAdminResponse.setBankAccount(bankAccountAdmin.getBankAccount());
                    bankAccountAdminResponse.setBankName(bankAccountAdmin.getBankName());
                    bankAccountAdminResponse.setBankAddress(bankAccountAdmin.getBankAddress());
                    bankAccountAdminResponse.setBankCardImage(bankAccountAdmin.getBankCardImage());
                    bankAccountAdminResponse.setDigitalCurrency(bankAccountAdmin.getDigitalCurrency());
                    bankAccountAdminResponse.setTypeBankAccountAdmin(String.valueOf(bankAccountAdmin.getTypeBankAccountAdmin()));
                    bankAccountAdminResponse.setAddressDigitalCurrency(bankAccountAdmin.getAddressDigitalCurrency());
                    bankAccountAdminResponse.setQrCodeDigitalCurrency(bankAccountAdmin.getQrCodeDigitalCurrency());
                    bankAccountAdminResponse.setAccountNumber(bankAccountAdmin.getAccountNumber());
                    bankAccountAdminResponse.setPrimaryAccount(bankAccountAdmin.getPrimaryAccount());
                    bankAccountAdminResponse.setCreatedDate(DateUtils.convertTimestampToDate(bankAccountAdmin.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (bankAccountAdmin.getUpdatedDate() != null) {
                        bankAccountAdminResponse.setUpdatedDate(DateUtils.convertTimestampToDate(bankAccountAdmin.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    bankAccountAdminResponses.add(bankAccountAdminResponse);
                }
            }
            pageResponse.setList(bankAccountAdminResponses);
            log.info("[INFO] [AdminServiceImp] [getListBankAccountAdminPaging] : Lấy danh sách thành công!!");
            return new BaseResponse<>().success(pageResponse);
        } else {
            log.error("[ERROR] [AdminServiceImp] [getListBankAccountAdminPaging]: " + MessageUnit.MESSAGE_VI_NO_DATA);
            return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
        }
    }

    @Override
    public BaseResponse<?> getCurrencyById(UUID id) {
        try {
            CurrencyAdmin currencyAdmin = currencyAdminRepository.getCurrencyAdminById(id);
            if (Objects.nonNull(currencyAdmin)) {
                CurrencyAdminResponse currencyAdminResponse = new CurrencyAdminResponse();
                currencyAdminResponse.setId(currencyAdmin.getId());
                currencyAdminResponse.setCurrency(currencyAdmin.getCurrency());
                currencyAdminResponse.setAmount(currencyAdmin.getAmount());
                currencyAdminResponse.setDescription(currencyAdmin.getDescription());
                currencyAdminResponse.setCreatedDate(DateUtils.convertTimestampToDate(currencyAdmin.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (currencyAdmin.getUpdatedDate() != null) {
                    currencyAdminResponse.setUpdatedDate(DateUtils.convertTimestampToDate(currencyAdmin.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                log.info("[INFO] [AdminServiceImp] [getCurrencyById] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(currencyAdminResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getCurrencyById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getCurrencyById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> approveMaster(ApproveMasterRequest request) {
        try {
            Optional<AccountTransaction> optionalAccountTransaction = accountTransactionRepository.findById(UUID.fromString(request.getId()));
            AccountTransaction accountTransactionUpdate = optionalAccountTransaction.get();

            if (!optionalAccountTransaction.isPresent()) {
                log.error("[ERROR] [AdminServiceImp] [approveMaster] " + request.getId() + " : " + MessageUnit.NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.NOT_FOUND_ACCT_TRAN_ID, " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID, " : " + MessageUnit.MESSAGE_EN_NOT_FOUND_ACCT_TRAN_ID, null);
            }

            if (RequestMasterEnum.SUCCESS.getType().equalsIgnoreCase(String.valueOf(accountTransactionUpdate.getRequestMaster()))) {
                log.error("[ERROR] [UserServiceImp] [approveMaster] " + "RequestMaster: " + MessageUnit.MESSAGE_VI_ACCOUNT_WAS_MASTER);
                return new BaseResponse<>().error(MessageUnit.ACCOUNT_WAS_MASTER, "RequestMaster: " + MessageUnit.MESSAGE_VI_ACCOUNT_WAS_MASTER, "RequestMaster : " + MessageUnit.MESSAGE_EN_ACCOUNT_WAS_MASTER, null);
            }

            if (RequestMasterEnum.APPROVE.getType().equalsIgnoreCase(request.getChoice())) {
                accountTransactionUpdate.setRequestMaster(RequestMasterEnum.valueOf(RequestMasterEnum.SUCCESS.getType()));
                accountTransactionUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                accountTransactionRepository.saveAndFlush(accountTransactionUpdate);
                return new BaseResponse<>().success();
            }

            if (RequestMasterEnum.CANCEL.getType().equalsIgnoreCase(String.valueOf(request.getChoice()))) {
                accountTransactionUpdate.setRequestMaster(RequestMasterEnum.valueOf(RequestMasterEnum.CANCEL.getType()));
                accountTransactionUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                accountTransactionRepository.saveAndFlush(accountTransactionUpdate);
                return new BaseResponse<>().error(MessageUnit.CANCEL_ACCOUNT_MASTER, "RequestMaster: " + MessageUnit.MESSAGE_VI_CANCEL_ACCOUNT_MASTER, "RequestMaster : " + MessageUnit.MESSAGE_EN_CANCEL_ACCOUNT_MASTER, null);
            }

            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [approveMaster]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    public String insertTransactionHistory(UUID transId, Double amount, Double beforeAmount, Double afterAmount, Double exchangeRate, String currency, String transType, String note) {
        //su call trigger
        String result = null;
        try {
            log.info("[INFO] [AdminServiceImp] [insertTransactionHistory]: call sequence nextval('get_ft_transaction_history')");
            String sequenceFTSql = "SELECT nextval('get_ft_transaction_history')";
            String FT = "FT" + String.valueOf(jdbcTemplate.queryForObject(sequenceFTSql, Object.class));
            log.info("[INFO] [AdminServiceImp] [insertTransactionHistory]:  " + FT);

            String sql = "SELECT p_insert_transaction_history(?,?,?,?,?,?,?,?,?)";
            log.info("[INFO] [AdminServiceImp] [insertTransactionHistory]: call trigger p_insert_transaction_history");
            log.info("[INFO] [AdminServiceImp] [insertTransactionHistory]: insert data :" + String.format("SELECT p_insert_transaction_history(%s,%s,%s,%s,%s,%s,%s,%s,%s)", transId.toString(), FT, String.valueOf(amount), String.valueOf(beforeAmount), String.valueOf(afterAmount), String.valueOf(exchangeRate), currency, transType, note));

            result = String.valueOf(jdbcTemplate.queryForObject(sql, new Object[]{transId, FT, amount, beforeAmount, afterAmount, exchangeRate, currency, transType, note}, Object.class));
            log.info("[INFO] [AdminServiceImp] [insertTransactionHistory]: result = " + result);
            return result;
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [insertTransactionHistory]: " + e.getMessage());
            return "99";
        }
    }

    @Override
    public BaseResponse<?> rejectEKYC(RejectEKYCRequest request) {
        try {
            UserProfile userProfile = userProfileRepository.getUserProfileID(UUID.fromString(request.getUserProfileId()));
            if (Objects.isNull(userProfile)) {
                log.error("[ERROR] [AdminServiceImp] [rejectEKYC]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

            //update verify EKYC từ chối chối
            userProfile.setVerifyIdentity(UserProfilEnum.REJECT);
            userProfile.setCreatedDate(userProfile.getCreatedDate());
            userProfile.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            userProfileRepository.save(userProfile);
            log.info("[INFO] [AdminServiceImp] [rejectEKYC] : update verify EKYC success!!");
            // Gửi mail từ chối
            sendRejectEKYCToMail(userProfile.getUser().getEmail(), request.getReason());
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [rejectEKYC]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }
    }

    @Override
    public BaseResponse<?> getLeverageCode() {
        try {
            LinkedList<String> leverageCode = new LinkedList<>();
            leverageCode = accountTransactionRepository.getListLeverageCode();
            if (!leverageCode.isEmpty()) {
                log.info("[INFO] [AdminServiceImp] [getLeverageCode] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(leverageCode);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getLeverageCode]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getLeverageCode]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateAccountTransaction(AccountTransactionRequest request) {
        try {
            // Truy vẫn xem group có tồn tại không?
            AccountTransaction accountTransactionExist
                    = accountTransactionRepository.getAccountTransaction(UUID.fromString(request.getTransTranId()));
            // không tồn tại thì báo lỗi
            if (Objects.isNull(accountTransactionExist)) {
                log.error("[ERROR] [AdminServiceImp] [updateAccountTransaction] " + request.getTransTranId() + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.NOT_FOUND_ACCT_TRAN_ID, request.getTransTranId() + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID, request.getTransTranId() + " : " + MessageUnit.MESSAGE_EN_NOT_FOUND_ACCT_TRAN_ID, null);
            }
            // empty validate
            if (!ValidateRequest.isNotEmpty(request.getLeverageCode())) {
                log.error("[ERROR] [AdminServiceImp] [updateAccountTransaction] " + "LeverageCode: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mã đòn bẩy: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "LeverageCode : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }
            if (!ValidateRequest.isNotEmpty(String.valueOf(request.getRequestMaster()))) {
                log.error("[ERROR] [AdminServiceImp] [updateAccountTransaction] " + "RequestMaster: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
                return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "RequestMaster: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "RequestMaster : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
            }

            // tồn tại thì update detele_date
            accountTransactionExist.setLeverageCode(request.getLeverageCode());
            if (RequestMasterEnum.REQUEST.getType().equals(request.getRequestMaster().toUpperCase())) {
                accountTransactionExist.setRequestMaster(RequestMasterEnum.REQUEST);
            } else if (RequestMasterEnum.SUCCESS.getType().equals(request.getRequestMaster().toUpperCase())) {
                accountTransactionExist.setRequestMaster(RequestMasterEnum.SUCCESS);
            } else if (RequestMasterEnum.CANCEL.getType().equals(request.getRequestMaster().toUpperCase())) {
                accountTransactionExist.setRequestMaster(RequestMasterEnum.CANCEL);
            }
            accountTransactionExist.setUpdatedDate(new Timestamp(System.currentTimeMillis()));

            accountTransactionRepository.save(accountTransactionExist);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getDetailByIdTcmarketParam(UUID id) {
        try {
            TcmarketParam tcmarketParam = tcmarketParamRepository.findById(id).get();
            if (Objects.nonNull(tcmarketParam)) {
                TcMarketParamResponse tcMarketParamResponse = new TcMarketParamResponse();
                tcMarketParamResponse.setId(tcmarketParam.getId());
                tcMarketParamResponse.setTcmarketKey(tcmarketParam.getTcmarketKey());
                tcMarketParamResponse.setTcmarketValue(tcmarketParam.getTcmarketValue());
                tcMarketParamResponse.setTcmarketDescription(tcmarketParam.getTcmarketDescription());
                tcMarketParamResponse.setCreatedDate(DateUtils.convertTimestampToDate(tcmarketParam.getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (tcmarketParam.getUpdatedDate() != null) {
                    tcMarketParamResponse.setUpdatedDate(DateUtils.convertTimestampToDate(tcmarketParam.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                log.info("[INFO] [AdminServiceImp] [getDetailByIdTcmarketParam] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(tcMarketParamResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getDetailByIdTcmarketParam]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getDetailByIdTcmarketParam]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getValueTcmarketParam() {
        try {
            List<TcmarketParam> tcmarketParamList = tcmarketParamRepository.getListTcmarketParam();
            if (tcmarketParamList.isEmpty()) {
                log.error("[ERROR] [AdminServiceImp] [getValueTcmarketParam]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            List<GetValueTcmarketParamResponse> getValueTcmarketParamResponses = new ArrayList<>();
            for (TcmarketParam tcmarketParam : tcmarketParamList) {
                GetValueTcmarketParamResponse getValueTcmarketParamResponse = new GetValueTcmarketParamResponse();
                getValueTcmarketParamResponse.setTcmarketValue(tcmarketParam.getTcmarketValue());
                getValueTcmarketParamResponse.setTcmarketKey(tcmarketParam.getTcmarketKey());
                getValueTcmarketParamResponses.add(getValueTcmarketParamResponse);
            }
            return new BaseResponse<>().success(getValueTcmarketParamResponses);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getValueTcmarketParam]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getSymbolsByIdGroup(UUID id) {
        try {
            List<Symbol> symbols = new ArrayList<>();
            symbols = symbolRepository.getSymbolsByGroupName(id);
            if (!symbols.isEmpty()) {
                log.info("[INFO] [AdminServiceImp] [getSymbolsByNameGroup] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(symbols);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getSymbolsByNameGroup]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getSymbolsByNameGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getGroupTransactionById(UUID id) {
        try {
            Group group = groupRepository.getGroupByGroupId(id);
            if (Objects.isNull(group)) {
                log.error("[ERROR] [AdminServiceImp] [getGroupTransactionById] " + ": group không tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            GroupAdminResponse groupAdminResponses = new GroupAdminResponse();
            groupAdminResponses.setId(String.valueOf(group.getId()));
            groupAdminResponses.setGroupName(group.getGroupName());
            groupAdminResponses.setDescription(group.getDescription());
            groupAdminResponses.setInitialDeposit(group.getInitialDeposit());
            groupAdminResponses.setType(String.valueOf(group.getType()));
            groupAdminResponses.setIcon(group.getIcon());
            groupAdminResponses.setCreatedDate(DateUtils.convertTimestampToDate(group.getCreatedDate(), MessageUnit.FORMAT_DATE));
            if (group.getUpdatedDate() != null) {
                groupAdminResponses.setUpdatedDate(DateUtils.convertTimestampToDate(group.getUpdatedDate(), MessageUnit.FORMAT_DATE));
            }
            return new BaseResponse<>().success(groupAdminResponses);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getGroupTransactionById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getSymbolById(UUID id) {
        try {
            Symbol symbol = symbolRepository.getSymbolById(id);
            if (Objects.isNull(symbol)) {
                log.error("[ERROR] [AdminServiceImp] [getSymbolById] " + ": group không tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            return new BaseResponse<>().success(symbol);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getGroupById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<PageResponse> getListTradePosition(String type, Integer page, Integer size) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setSize(size);
            pageResponse.setPage(page);
            Pageable pageable = PageRequest.of(page, size);
            List<TransactionTrade> transactionTradeList = new ArrayList<>();
            int count = 0;
            if (MessageUnit.TYPE_OPEN_TRADE.equals(type.toUpperCase())) {
                transactionTradeList = transactionTradeRepository.getOpenPositionAdmin(pageable);
                count = transactionTradeRepository.countGetOpenPositionAdmin();
            }
            if (MessageUnit.TYPE_ACTIVE_TRADE.equals(type.toUpperCase())) {
                transactionTradeList = transactionTradeRepository.getActivePositionAdmin(pageable);
                count = transactionTradeRepository.countGetActivePositionAdmin();
            }
            if (MessageUnit.TYPE_CLOSE_TRADE.equals(type.toUpperCase())) {
                transactionTradeList = transactionTradeRepository.getCloseTradeAdmin(pageable);
                count = transactionTradeRepository.countGetCloseTradeAdmin();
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
                log.info("[INFO] [AdminServiceImp] [getListTradePosition] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(pageResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getListTradePosition]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getListTradePosition]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateTransactionOrder(TransactionTradeRequest request) {
        try {
            TransactionTrade transactionTrade = transactionTradeRepository.getTransactionTradeById(request.getId());

            if (Objects.nonNull(transactionTrade)) {
                transactionTrade.setOpenPrice(request.getOpenPrice());
                transactionTrade.setTakeProfit(request.getTakeProfit());
                transactionTrade.setStopLoss(request.getStopLoss());
                transactionTradeRepository.saveAndFlush(transactionTrade);
                return new BaseResponse<>().success(transactionTrade);
            }
            log.error("[ERROR] [AdminServiceImp] [updateTransactionOrder] " + ": Id TransactionTrade Không Tồn Tại");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateTransactionOrder]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> updateCloseOrder(String id) {
        try {
            TransactionTrade transactionTrade = transactionTradeRepository.getTransactionTradeById(id);
            if (Objects.nonNull(transactionTrade)) {
                transactionTrade.setSide(TransactionTradeSideEnum.CANCEL);
                transactionTradeRepository.saveAndFlush(transactionTrade);
                return new BaseResponse<>().success(transactionTrade);
            }
            log.error("[ERROR] [AdminServiceImp] [updateCloseOrder] " + ": Id TransactionTrade Không Tồn Tại");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateCloseOrder]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getAllSymbols() {
        try {
            String sql = "SELECT get_all_symbols()";
            String listSymbols = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

            Map<String, String> dataMap = getAllStringData();
            JSONObject jsonRedis = mapToJsonObject(dataMap);

            JSONArray jsonObject = new JSONArray(listSymbols);

            for (int i = 0; i < jsonObject.length(); i++) {
                JSONObject symbol = jsonObject.getJSONObject(i);
                String exchange = symbol.getString(MessageUnit.FIELD_EXCHANGE_JSON);
                String symbolCode = symbol.getString(MessageUnit.FIELD_SYMBOL_CODE_JSON);

                String keyInJsonBid = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_BID_JSON;
                String keyInJsonSpread = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_SPREAD_JSON;
                String keyInJsonChp = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_CHP_JSON;

                double noneValue = 0.0;
                if (jsonRedis.has(keyInJsonBid) && jsonRedis.has(keyInJsonSpread)) {
                    String bidValue = jsonRedis.getString(keyInJsonBid);
                    String spreadValue = jsonRedis.getString(keyInJsonSpread);
                    double doubleBidValue = Double.parseDouble(bidValue);
                    int spreadRandom = Integer.parseInt(spreadValue);
                    symbol.put(MessageUnit.FIELD_BID_JSON, doubleBidValue);
                    symbol.put(MessageUnit.FIELD_SPREAD_JSON, spreadRandom);
                    double doubleAskValue = doubleBidValue + spreadRandom;
                    symbol.put(MessageUnit.FIELD_ASK_JSON, doubleAskValue);
                } else {
                    symbol.put(MessageUnit.FIELD_BID_JSON, noneValue);
                    symbol.put(MessageUnit.FIELD_ASK_JSON, noneValue);
                    symbol.put(MessageUnit.FIELD_SPREAD_JSON, noneValue);
                }

                if (jsonRedis.has(keyInJsonChp)) {
                    String chpValue = jsonRedis.getString(keyInJsonChp);
                    double doubleChpValue = Double.parseDouble(chpValue);
                    symbol.put(MessageUnit.FIELD_CHP_JSON, doubleChpValue);
                } else {
                    symbol.put(MessageUnit.FIELD_CHP_JSON, noneValue);
                }
            }
            String jsonString = jsonObject.toString();
            Gson gson = new Gson();
            Object convertJSON = gson.fromJson(jsonString, Object.class);

            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<CurrencyAdminResponse> getCurrencyByCode(String code) {
        CurrencyAdmin currency = currencyAdminRepository.getCurrency(code.toUpperCase());
        if (Objects.nonNull(currency)) {
            CurrencyAdminResponse currencyAdminResponse = new CurrencyAdminResponse();
            currencyAdminResponse.setId(currency.getId());
            currencyAdminResponse.setCurrency(currency.getCurrency());
            currencyAdminResponse.setAmount(currency.getAmount());
            currencyAdminResponse.setDescription(currency.getDescription());
            currencyAdminResponse.setCreatedDate(DateUtils.convertTimestampToDate(currency.getCreatedDate(), MessageUnit.FORMAT_DATE));
            if (currency.getUpdatedDate() != null) {
                currencyAdminResponse.setUpdatedDate(DateUtils.convertTimestampToDate(currency.getUpdatedDate(), MessageUnit.FORMAT_DATE));
            }
            return new BaseResponse<>().success(currencyAdminResponse);
        }
        log.error("[ERROR] [AdminServiceImp] [getCurrencyByCode]: " + "Không có currency admin : " + code);
        return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

    }

    @Override
    public BaseResponse<PageResponse> getOrderTradeById(String id) {
        try {
            TransactionTrade transactionTrade = transactionTradeRepository.getTransactionTradeById(id);
            if (Objects.nonNull(transactionTrade)) {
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
                if (transactionTrade.getSideBefore() != null) {
                    transactionTradeResponse.setSideBefore(transactionTrade.getSideBefore());
                }
//                if (transactionTrade.getOpenTime() != null) {
//                    transactionTradeResponse.setOpenTime(DateUtils.convertTimestampToDate(transactionTrade.getOpenTime(), MessageUnit.FORMAT_DATE));
//                }
//                if (transactionTrade.getCloseTime() != null) {
//                    transactionTradeResponse.setCloseTime(DateUtils.convertTimestampToDate(transactionTrade.getCloseTime(), MessageUnit.FORMAT_DATE));
//                }
                transactionTradeResponse.setReason(transactionTrade.getReason());
                if (transactionTrade.getCreatedDate() != null) {
                    transactionTradeResponse.setCreatedDate(DateUtils.convertTimestampToDate(transactionTrade.getCreatedDate(), MessageUnit.FORMAT_DATE));
                }
                if (transactionTrade.getUpdatedDate() != null) {
                    transactionTradeResponse.setUpdatedDate(DateUtils.convertTimestampToDate(transactionTrade.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
                log.info("[INFO] [AdminServiceImp] [getOrderTradeById] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(transactionTradeResponse);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getOrderTradeById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getUserDetailEkycById(UUID id) {
        try {
            Optional<User> userDetailOptional = userRepository.findById(id);
            if (!userDetailOptional.isPresent()) {
                log.error("[ERROR] [AdminServiceImp] [getUserDetailEkycById] " + id + " : Profile không tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            User userDetail = userDetailOptional.get();
            UserProfile userProfileList = userProfileRepository.getListUserProfileIDPending(userDetail.getId());
            //build response
            UserDetailResponse result = new UserDetailResponse();
            result.setId(userDetail.getId());
            result.setName(userDetail.getName());
            result.setPhoneNumber(userDetail.getPhoneNumber());
            result.setEmail(userDetail.getEmail());
            result.setVerifyOTP(userDetail.getVerifyOTP());
            result.setRequestIb(String.valueOf(userDetail.getRequestIb()));
            result.setIsAdmin(userDetail.getIsAdmin());
            result.setLinkAvatar(userDetail.getLinkAvatar());
            result.setCreatedDate(DateUtils.convertTimestampToDate(userDetail.getCreatedDate(), MessageUnit.FORMAT_DATE));
            if (userDetail.getUpdatedDate() != null) {
                result.setUpdatedDate(DateUtils.convertTimestampToDate(userDetail.getUpdatedDate(), MessageUnit.FORMAT_DATE));
            }
            if (!userDetail.getBankAccounts().isEmpty()) {
                List<UserDetailResponse.BankAccount> accounts = new ArrayList<>();
                Set<BankAccount> list = userDetail.getBankAccounts();
                list.stream().forEach(accountBank -> {
                    UserDetailResponse.BankAccount account = new UserDetailResponse.BankAccount();
                    account.setId(String.valueOf(accountBank.getId()));
                    account.setBankName(accountBank.getBankName());
                    account.setAccountName(accountBank.getAccountName());
                    account.setAccountNumber(accountBank.getAccountNumber());
                    account.setTypeBankAccount(accountBank.getTypeBankAccount().getType());
                    account.setAddressDigitalCurrency(accountBank.getAddressDigitalCurrency());
                    account.setNetworkDigitalCurrency(accountBank.getNetworkDigitalCurrency());
                    account.setQrCodeDigital(accountBank.getQrCodeDigital());
                    if (accountBank.getCreatedDate() != null) {
                        account.setCreatedDate(DateUtils.convertTimestampToDate(accountBank.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    if (accountBank.getUpdatedDate() != null) {
                        account.setUpdatedDate(DateUtils.convertTimestampToDate(accountBank.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    accounts.add(account);
                });
                result.setBankAccounts(accounts);
            }
            if (!userDetail.getUserProfile().isEmpty()) {
                if (Objects.nonNull(userProfileList)) {
                    UserDetailResponse.UserProfile userProfile = new UserDetailResponse.UserProfile();
                    userProfile.setId(userProfileList.getId());
                    userProfile.setCountry(userProfileList.getCountry());
                    userProfile.setCity(userProfileList.getCity());
                    userProfile.setDistrict(userProfileList.getDistrict());
                    userProfile.setAddress(userProfileList.getAddress());
                    userProfile.setTypeIdentity(userProfileList.getTypeIdentity().getStatus());
                    userProfile.setIdentifyName(userProfileList.getIdentifyName());
                    userProfile.setIdentifyNumber(userProfileList.getIdentifyNumber());
                    userProfile.setIssueDate(userProfileList.getIssueDate());
                    userProfile.setIssuePlace(userProfileList.getIssuePlace());
                    userProfile.setFrontIdentityImage(userProfileList.getFrontIdentityImage());
                    userProfile.setBehideIdentityImage(userProfileList.getBehideIdentityImage());
                    userProfile.setVerifyIdentity(userProfileList.getVerifyIdentity().getStatus());
                    if (userProfileList.getCreatedDate() != null) {
                        userProfile.setCreatedDate(DateUtils.convertTimestampToDate(userProfileList.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    if (userProfileList.getUpdatedDate() != null) {
                        userProfile.setUpdatedDate(DateUtils.convertTimestampToDate(userProfileList.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    result.setUserProfile(userProfile);
                }
            }

            if (!userDetail.getAccountTransactions().isEmpty()) {
                List<UserDetailResponse.TransactionAccount> accounts = new ArrayList<>();
                Set<AccountTransaction> list = userDetail.getAccountTransactions();
                list.stream().forEach(accountTransaction -> {
                    UserDetailResponse.TransactionAccount account = new UserDetailResponse.TransactionAccount();
                    account.setId(accountTransaction.getId());
                    account.setTransactionAccount(accountTransaction.getTransactionAccount());
                    account.setCurrency(String.valueOf(accountTransaction.getCurrency()));
                    account.setBalance(accountTransaction.getBalance());
                    account.setLeverageCode(accountTransaction.getLeverageCode());
                    account.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                    account.setCreatedDate(DateUtils.convertTimestampToDate(accountTransaction.getCreatedDate(), MessageUnit.FORMAT_DATE));
                    if (accountTransaction.getUpdatedDate() != null) {
                        account.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransaction.getUpdatedDate(), MessageUnit.FORMAT_DATE));
                    }
                    account.setEquity(accountTransaction.getEquity());
                    account.setMargin(accountTransaction.getMargin());
                    account.setCredit(accountTransaction.getCredit());
                    account.setForWithdrawal(accountTransaction.getForWithdrawal());
                    account.setGroupName(accountTransaction.getGroup().getGroupName());
                    account.setGroupType(String.valueOf(accountTransaction.getGroup().getType()));
                    account.setGroupIcon(accountTransaction.getGroup().getIcon());
                    accounts.add(account);
                });
                result.setTransactionAccounts(accounts);
            }

            return new BaseResponse<>().success(result);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getUserDetailEkycById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> createTransactionBonus(TransactionBonusRequest request) {
        try {
            // Check tai khoan giao dich
            AccountTransaction isCheckAccountTran = accountTransactionRepository.getAccountTransaction(request.getTransId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [AccountServiceImp] [createTransactionBonus] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            if (GroupEnum.DEMO.equals(isCheckAccountTran.getGroup().getType())) {
                log.error("[ERROR] [AccountServiceImp] [createTransactionBonus] " + " : " + "Tài khoản demo không được nạp tiền");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            Double beforeAcctTranWithdraw = isCheckAccountTran.getBalance();
            Double afterAcctTranWithdraw = 0.0;

            //Luu lai lich su giao dịch
            CurrencyAdmin currencyAdmin = currencyAdminRepository.getAmountCurrencyAdmin();
            Double exchangeRate;
            if (Objects.nonNull(currencyAdmin)) {
                exchangeRate = Double.parseDouble(currencyAdmin.getAmount());
            } else {
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            TransactionBonus transactionBonus = new TransactionBonus();
            transactionBonus.setTransId(request.getTransId());
            transactionBonus.setAmount(request.getAmount());
            transactionBonus.setCurrency(AccountTransactionEnum.USD);
            transactionBonus.setExchangeRate(exchangeRate);
            if (TransactionBonusEnum.ADD.getType().equals(request.getStatus().toUpperCase())) {
                transactionBonus.setStatus(TransactionBonusEnum.ADD);
                isCheckAccountTran.setBalance(isCheckAccountTran.getBalance() + request.getAmount());
                afterAcctTranWithdraw = beforeAcctTranWithdraw + request.getAmount();
            } else if (TransactionBonusEnum.DEDUCT.getType().equals(request.getStatus().toUpperCase())) {
                transactionBonus.setStatus(TransactionBonusEnum.DEDUCT);
                Double resultBalance = isCheckAccountTran.getBalance() - request.getAmount();
                if (resultBalance > 0.0) {
                    isCheckAccountTran.setBalance(resultBalance);
                    afterAcctTranWithdraw = beforeAcctTranWithdraw - request.getAmount();
                } else {
                    isCheckAccountTran.setBalance(0.0);
                    afterAcctTranWithdraw = 0.0;
                }
            } else {
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            transactionBonus.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            accountTransactionRepository.save(isCheckAccountTran);
            transactionBonusRepository.save(transactionBonus);


            log.info("[INFO] [AccountServiceImp] [transferAccountTransaction] [createWithdrawalByAdmin]: " + "Lưu biến động số dư tài khoản rút tiền");
            insertTransactionHistory(isCheckAccountTran.getId(), request.getAmount(), beforeAcctTranWithdraw, afterAcctTranWithdraw, exchangeRate, request.getCurrency(), TransactionHistoryEnum.BONUS.getType(), null);

            //Cập nhật lại thông tin số dư trên Redis
            RedisData redisDataWithdraw = new RedisData(redisService, MessageUnit.TOTAL_BALANCE_REDIS + ":" + isCheckAccountTran.getId().toString(), afterAcctTranWithdraw);
            redisDataWithdraw.start();

            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [createTransactionBonus]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getAllBank() {
        try {
            List<BankCode> bankCodeList = bankCodeRepository.findAll();
            if (!bankCodeList.isEmpty()) {
                log.info("[INFO] [AdminServiceImp] [getAllBank] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(bankCodeList);
            } else {
                log.error("[ERROR] [AdminServiceImp] [getAllBank]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getAllBank]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }
    }

    @Override
    public BaseResponse<?> getBankByCode(String code) {
        try {
            BankCode bankCode = bankCodeRepository.getBankByCode(code);
            if (Objects.nonNull(bankCode)) {
                return new BaseResponse<>().success(bankCode);
            }
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [getBankByCode]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListTreeIbForClient(HttpServletRequest request, String requestEmail) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [authenticateCustomer] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            //Check admin
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = userRepository.checkLoginCustomerByAdmin(email.trim());
            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [authenticateCustomer] " + "Không Phải Admin Request");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            if (requestEmail.equals("")) {
                String sql = "SELECT get_list_tree_ib('" + isCheckUserExits.getId() + "')";
                String listTreeIB = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
                Gson json = new Gson();
                Object convertJSON = json.fromJson(listTreeIB, Object.class);
                if (Objects.isNull(convertJSON)) {
                    log.error("[ERROR] [UserServiceImp] [getListTreeIbForClient]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                    return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
                }
                return new BaseResponse<>().success(convertJSON);
            } else {
                User user = userRepository.findByEmail(requestEmail);
                String sql = "SELECT get_tree_for_user('" + user.getUserIb() + "')";
                String listTreeIB = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));
                Gson json = new Gson();
                Object convertJSON = json.fromJson(listTreeIB, Object.class);
                if (Objects.isNull(convertJSON)) {
                    log.error("[ERROR] [UserServiceImp] [getListTreeIbForClient]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                    return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
                }
                return new BaseResponse<>().success(convertJSON);
            }
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getLinkIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> createVaBankMsbVa(String expiryDate) {
        //Login Bank Ms Va
        DoAuthBankMsbVaRequest doAuthBankMsbVaRequest = new DoAuthBankMsbVaRequest();
        doAuthBankMsbVaRequest.setMId(applicationProperties.getMId());
        doAuthBankMsbVaRequest.setTId(applicationProperties.getTId());

        BaseResponseBankMsbVa<DoAuthBankMsbVaResponse> doAuthBankMsbVaResponse = CallApiUtils.doAuth(applicationProperties.getUrlBase() + MessageUnit.BANK_MSB_VA_DO_AUTH, doAuthBankMsbVaRequest);
        if (Objects.isNull(doAuthBankMsbVaResponse)) {
            log.error("[ERROR] [IbServiceImp] [createVaBankMsbVa]: doAuthBankMsbVaResponse login thất bại!!!");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
        CreateVABankMsbVaRequest createVABankMsbVaRequest = new CreateVABankMsbVaRequest();
        createVABankMsbVaRequest.setTId(applicationProperties.getTId());
        createVABankMsbVaRequest.setMId(applicationProperties.getMId());
        createVABankMsbVaRequest.setMerchantName(applicationProperties.getMerchantName());
        createVABankMsbVaRequest.setServiceCode(applicationProperties.getServiceCode());
        createVABankMsbVaRequest.setTokenKey(doAuthBankMsbVaResponse.getRespDomain().getAccessToken());

        String sequenceAccountNumberSql = "SELECT nextval('get_sequence_account_number_va_bank_mgs')";
        String accountNumber = applicationProperties.getAccountNumber() + String.valueOf(jdbcTemplate.queryForObject(sequenceAccountNumberSql, Object.class));

        BankMsbVaInfo bankMsbVaInfo = new BankMsbVaInfo();
        bankMsbVaInfo.setAccountNumber(accountNumber);
        bankMsbVaInfo.setName(applicationProperties.getName());
        bankMsbVaInfo.setReferenceNumber(applicationProperties.getReferenceNumber());
        bankMsbVaInfo.setEmail(applicationProperties.getEmail());
        bankMsbVaInfo.setPayType(applicationProperties.getPayType());
        bankMsbVaInfo.setMaxAmount(applicationProperties.getMaxAmount());
        bankMsbVaInfo.setMinAmount(applicationProperties.getMinAmount());
        bankMsbVaInfo.setEqualAmount(applicationProperties.getEqualAmount());
        bankMsbVaInfo.setDetail1(applicationProperties.getDetail1());
        bankMsbVaInfo.setDetail2(applicationProperties.getDetail2());
        bankMsbVaInfo.setDetail3(applicationProperties.getDetail3());
        bankMsbVaInfo.setEmail(applicationProperties.getEmail());
        bankMsbVaInfo.setPhone(applicationProperties.getPhone());
        bankMsbVaInfo.setExpiryDate(expiryDate.substring(0, 19));
        bankMsbVaInfo.setStatus(applicationProperties.getStatus());

        List<BankMsbVaInfo> bankMsbVaInfos = new ArrayList<>();
        bankMsbVaInfos.add(bankMsbVaInfo);

        createVABankMsbVaRequest.setRows(bankMsbVaInfos);

        BaseResponseBankMsbVa<CreateVABankMsbVaResponse> createVABankMsbVaResponse = CallApiUtils.createVA(applicationProperties.getUrlBase() + MessageUnit.BANK_MSB_VA_CREATE_VA, createVABankMsbVaRequest);

        if (Objects.isNull(createVABankMsbVaResponse)) {
            log.error("[ERROR] [IbServiceImp] [createVaBankMsbVa]: createVABankMsbVaResponse tạo tài khoản thất bại!!!");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
        if (MessageUnit.ACCOUNT_VA_EXITS.equals(createVABankMsbVaResponse.getRespDomain().getRows().get(0).getResponseCode())) {
            log.error("[ERROR] [IbServiceImp] [createVaBankMsbVa]: createVABankMsbVaResponse: " + MessageUnit.ACCOUNT_VA_EXITS.equals(createVABankMsbVaResponse.getRespDomain().getRows().get(0).getResponseDesc()));
            return new BaseResponse<>().error(MessageUnit.ACCOUNT_VA_EXITS, MessageUnit.MESSAGE_VI_ACCOUNT_VA_EXITS, MessageUnit.MESSAGE_EN_ACCOUNT_VA_EXITS, null);
        }
        if (MessageUnit.CREATE_VA_SUCCESS.equals(createVABankMsbVaResponse.getRespDomain().getRows().get(0).getResponseCode())) {
            try {

                BankAccountAdmin bankAccountAdmin = new BankAccountAdmin();
                bankAccountAdmin.setAccountNumber(createVABankMsbVaResponse.getRespDomain().getRows().get(0).getAccountNumber());
                bankAccountAdmin.setBankName(applicationProperties.getBankName());
                bankAccountAdmin.setBankAccount(createVABankMsbVaResponse.getRespDomain().getRows().get(0).getName());
                bankAccountAdmin.setTypeBankAccountAdmin(BankAccountAdminEnum.BANK);
                bankAccountAdmin.setPrimaryAccount(1);
                bankAccountAdmin.setBin(applicationProperties.getBin());
                bankAccountAdmin.setCreatedDate(new Timestamp(System.currentTimeMillis()));
                bankAccountAdmin.setExpiryDate(DateUtils.convertStringToTimestamp(expiryDate, MessageUnit.FORMAT_DATE_SECOND));
                bankAccountAdminRepository.save(bankAccountAdmin);
                return new BaseResponse<>().success(bankAccountAdmin);
            } catch (Exception e) {
                log.error("[ERROR] [IbServiceImp] [createVaBankMsbVa]: " + e.getMessage());
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
        }
        return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
    }

    @Override
    public BaseResponse<?> updateSpreadByIdSymbol(UpdateSpreadResponse updateSpreadResponse) {
        if (!ValidateRequest.isNotEmpty(updateSpreadResponse.getIdSymbol())) {
            log.error("[ERROR] [AdminServiceImp] [updateSpreadByIdSymbol] " + "idSymbol: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "idSymbol: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "idSymbol : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(updateSpreadResponse.getSpread())) {
            log.error("[ERROR] [AdminServiceImp] [updateSpreadByIdSymbol] " + "spread: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "spread: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "spread : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (Integer.parseInt(updateSpreadResponse.getSpread()) < 0) {
            log.error("[ERROR] [AdminServiceImp] [updateSpreadByIdSymbol] " + "spread: " + MessageUnit.MESSAGE_VI_VALIDATE_SPREAD);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, "spread: " + MessageUnit.MESSAGE_VI_VALIDATE_SPREAD, "spread : " + MessageUnit.MESSAGE_EN_VALIDATE_SPREAD, null);
        }

        try {
            Symbol symbol = symbolRepository.getSymbolById(UUID.fromString(updateSpreadResponse.getIdSymbol()));
            // không tồn tại thì báo lỗi
            if (Objects.isNull(symbol)) {
                log.error("[ERROR] [AdminServiceImp] [updateSpreadByIdSymbol] " + symbol + " : " + MessageUnit.SYMBOL_NOT_EXITS);
                return new BaseResponse<>().error(MessageUnit.SYMBOL_NOT_EXITS, updateSpreadResponse.getIdSymbol() + " : " + MessageUnit.MESSAGE_VI_SYMBOL_NOT_EXITS, updateSpreadResponse.getIdSymbol() + " : " + MessageUnit.MESSAGE_EN_SYMBOL_NOT_EXITS, null);
            }

            symbol.setSpread(Integer.valueOf(updateSpreadResponse.getSpread()));
            symbolRepository.save(symbol);

            UpdateSpreadResponse symbolUpdate = new UpdateSpreadResponse();
            symbolUpdate.setIdSymbol(updateSpreadResponse.getIdSymbol());
            symbolUpdate.setSpread(updateSpreadResponse.getSpread());
            return new BaseResponse<>().success(symbolUpdate);
        } catch (Exception e) {
            log.error("[ERROR] [AdminServiceImp] [updateGroup]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }


    private void sendOptToMail(String mailTo, String OTP) {
        log.info("[INFO] [AdminServiceImp] [sendOptToMail] : sentTo " + mailTo + " ,OTP= " + OTP);
        //build context to mail
        SimpleMailMessage mailMessageOTP = MailUtil.buildContentMail(mailTo, MessageUnit.SUBJECT_OTP, MessageUnit.TEXT_OTP + OTP);
        mailSender.send(mailMessageOTP);
    }

    private void sendRejectEKYCToMail(String mailTo, String reason) {
        log.info("[INFO] [AdminServiceImp] [sendRejectEKYCToMail] : sentTo " + mailTo + " ,reason : " + reason);
        //build context to mail
        SimpleMailMessage mailMessageOTP = MailUtil.buildContentMail(mailTo, MessageUnit.SUBJECT_REJECT_EKYC, MessageUnit.TEXT_REJECT_EKYC + reason);
        mailSender.send(mailMessageOTP);
    }
}
