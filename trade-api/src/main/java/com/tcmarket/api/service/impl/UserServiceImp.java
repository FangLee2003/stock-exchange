package com.tcmarket.api.service.impl;

import com.google.gson.Gson;

import java.util.regex.Pattern;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.constants.MessageUnit;
import com.tcmarket.api.dto.request.*;


import com.tcmarket.api.dto.response.*;
import com.tcmarket.api.entity.*;
import com.tcmarket.api.enums.*;
import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.UserProfilEnum;
import com.tcmarket.api.reponsitory.*;
import com.tcmarket.api.service.JwtUserDetailsService;
import com.tcmarket.api.service.RedisService;
import com.tcmarket.api.service.UserService;
import com.tcmarket.api.utils.DateUtils;
import com.tcmarket.api.utils.JwtTokenUtil;
import com.tcmarket.api.utils.MailUtil;
import com.tcmarket.api.utils.ValidateRequest;
import org.json.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.json.JSONObject;

@Service
public class UserServiceImp implements UserService {
    private static final Logger log = LoggerFactory.getLogger(UserServiceImp.class);
    private final UserRepository repository;
    private final SendContactRepository sendContactRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtUserDetailsService jwtUserDetailsService;
    private final JwtTokenUtil jwtTokenUtil;
    private final JavaMailSender mailSender;
    private final UserOTPRepository userOTPRepository;
    private final UserProfileRepository userProfileRepository;
    private final BankAccountRepository bankAccountRepository;
    private final LeverageRepository leverageRepository;
    private final GroupRepository groupRepository;
    private final GroupSymbolRepository groupSymbolRepository;

    private final AccountTransactionRepository accountTransactionRepository;
    private final GroupMapSymbolRepository groupMapSymbolRepository;
    private final JdbcTemplate jdbcTemplate;

    private final TransactionRequestRepository transactionRequestRepository;
    private final CurrencyAdminRepository currencyAdminRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final SymbolFavouritesRepository symbolFavouritesRepository;
    private final SymbolRepository symbolRepository;
    private final IbRegisterRepository ibRegisterRepository;
    private final RedisService redisService;
    private final TcmarketParamRepository tcmarketParamRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisTemplate redisTemplate;
    private JSONObject group;
    private final ReportProfitRepository reportProfitRepository;

    @Value("${configuration.configurationDateRequest}")
    int configurationDateRequest;

    public UserServiceImp(UserRepository repository, SendContactRepository sendContactRepository, AuthenticationManager authenticationManager, JwtUserDetailsService jwtUserDetailsService, JwtTokenUtil jwtTokenUtil, JavaMailSender mailSender, UserOTPRepository userOTPRepository, UserProfileRepository userProfileRepository, BankAccountRepository bankAccountRepository, LeverageRepository leverageRepository, GroupRepository groupRepository, GroupSymbolRepository groupSymbolRepository, AccountTransactionRepository accountTransactionRepository, GroupMapSymbolRepository groupMapSymbolRepository, JdbcTemplate jdbcTemplate, TransactionRequestRepository transactionRequestRepository, CurrencyAdminRepository currencyAdminRepository, PaymentMethodRepository paymentMethodRepository, SymbolFavouritesRepository symbolFavouritesRepository, SymbolRepository symbolRepository, IbRegisterRepository ibRegisterRepository, RedisService redisService, TcmarketParamRepository tcmarketParamRepository, StringRedisTemplate stringRedisTemplate, RedisTemplate redisTemplate, ReportProfitRepository reportProfitRepository) {
        this.repository = repository;
        this.sendContactRepository = sendContactRepository;
        this.authenticationManager = authenticationManager;
        this.jwtUserDetailsService = jwtUserDetailsService;
        this.jwtTokenUtil = jwtTokenUtil;
        this.mailSender = mailSender;
        this.userOTPRepository = userOTPRepository;
        this.userProfileRepository = userProfileRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.leverageRepository = leverageRepository;
        this.groupRepository = groupRepository;
        this.groupSymbolRepository = groupSymbolRepository;
        this.accountTransactionRepository = accountTransactionRepository;
        this.groupMapSymbolRepository = groupMapSymbolRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.transactionRequestRepository = transactionRequestRepository;
        this.currencyAdminRepository = currencyAdminRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.symbolFavouritesRepository = symbolFavouritesRepository;
        this.symbolRepository = symbolRepository;
        this.ibRegisterRepository = ibRegisterRepository;
        this.redisService = redisService;
        this.tcmarketParamRepository = tcmarketParamRepository;
        this.stringRedisTemplate = stringRedisTemplate;
        this.redisTemplate = redisTemplate;
        this.reportProfitRepository = reportProfitRepository;
    }

    @Override
    public BaseResponse<?> register(UserRegisterRequest request) {
        //validate request
        if (!ValidateRequest.validateEmail(request.getEmail())) {
            log.error("[ERROR] [UserServiceImp] [register] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
//        if (ValidateRequest.validatePhone(request.getPhone())) {
//            log.error("[ERROR] [UserServiceImp] [register] " + request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
//            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
//        }
        if (!ValidateRequest.isNotEmpty(request.getUserName())) {
            log.error("[ERROR] [UserServiceImp] [register] " + "Username: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên đăng nhập : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Username : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getPassword())) {
            log.error("[ERROR] [UserServiceImp] [register] " + "Password: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mật khẩu : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Password: " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.error("[ERROR] [UserServiceImp] [register] " + request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS);
            return new BaseResponse<>().error(MessageUnit.NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_EN_NO_MATCHING_FIELDS, null);
        }
        //Check xem user đã tồn tại chưa?
        User isCheckUserExits = repository.findByEmail(request.getEmail().trim());

        try {
            if (Objects.nonNull(isCheckUserExits)) {
                if (Objects.nonNull(isCheckUserExits.getVerifyOTP())) {
                    log.error("[ERROR] [UserServiceImp] [register] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                    return new BaseResponse<>().error(MessageUnit.USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
                }
                isCheckUserExits.setEmail(request.getEmail());
                isCheckUserExits.setName(request.getUserName());
                isCheckUserExits.setPhoneNumber(request.getPhone());
                isCheckUserExits.setPassword(request.getPassword());
                isCheckUserExits.setIsAdmin(0);
                isCheckUserExits.setRequestIb(IbRequestEnum.INIT);
                isCheckUserExits.setStatus(AccountLockEnum.OPEN);
                isCheckUserExits.setCreatedDate(isCheckUserExits.getCreatedDate());
                isCheckUserExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                repository.save(isCheckUserExits);
                //Update OTp cũ thành hết hạn
                List<UserOTP> listOTPNoExpiredDate = userOTPRepository.getListOTPNoExpiredDate(request.getEmail().trim());
                listOTPNoExpiredDate.forEach(m -> m.setExpiredDate(new Timestamp(System.currentTimeMillis())));
                userOTPRepository.saveAll(listOTPNoExpiredDate);
                //Save OTP
                String otp = MailUtil.generateOTP();
                UserOTP newOTP = new UserOTP();
                newOTP.setEmail(request.getEmail().trim());
                newOTP.setOtp(otp);
                newOTP.setExpiredDate(new Timestamp(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)));
                userOTPRepository.save(newOTP);
                //send OTP to device for verify OTP
                sendOptToMail(request.getEmail(), otp);
                return new BaseResponse<>().success(isCheckUserExits);
            } else {
                User user = new User();
                user.setEmail(request.getEmail());
                user.setName(request.getUserName());
                user.setPhoneNumber(request.getPhone());
                user.setPassword(request.getPassword());
                user.setIsAdmin(0);
                user.setRequestIb(IbRequestEnum.INIT);
                user.setStatus(AccountLockEnum.OPEN);
                user.setCreatedDate(new Timestamp(System.currentTimeMillis()));
                repository.save(user);
                //Save OTP
                String otp = MailUtil.generateOTP();
                UserOTP newOTP = new UserOTP();
                newOTP.setEmail(request.getEmail().trim());
                newOTP.setOtp(otp);
                newOTP.setExpiredDate(new Timestamp(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)));
                userOTPRepository.save(newOTP);
                //send OTP to device for verify OTP
                sendOptToMail(request.getEmail(), otp);
                return new BaseResponse<>().success(user);
            }

        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> authenticate(JWTRequest request) {
        try {
            User users = repository.getUserAuthenticate(request.getEmail().trim());
            if (Objects.nonNull(users)) {
                if (AccountLockEnum.LOCK.equals(users.getStatus())) {
                    log.error("[ERROR] [UserServiceImp] [authenticate] " + request.getEmail() + " : " + AccountLockEnum.LOCK.getDescription());
                    return new BaseResponse<>().error(MessageUnit.LOCK_ACCOUNT, MessageUnit.MESSAGE_VI_LOCK_ACCOUNT, MessageUnit.MESSAGE_EN_LOCK_ACCOUNT, null);
                }
                if (!users.getPassword().equals(request.getPassword().trim())) {
                    log.error("[ERROR] [UserServiceImp] [authenticate] " + " : " + "Mật khẩu không tồn tại");
                    return new BaseResponse<>().error(MessageUnit.USER_EXITS_WRONG_PASS, MessageUnit.MESSAGE_VI_USER_EXITS_WRONG_PASS, MessageUnit.MESSAGE_EN_USER_EXITS_WRONG_PASS, null);
                }
                if (users.getVerifyOTP() == null) {

                    //Update OTp cũ thành hết hạn
                    List<UserOTP> listOTPNoExpiredDate = userOTPRepository.getListOTPNoExpiredDate(request.getEmail().trim());
                    listOTPNoExpiredDate.forEach(m -> m.setExpiredDate(new Timestamp(System.currentTimeMillis())));

                    //Save OTP
                    String otp = MailUtil.generateOTP();
                    UserOTP newOTP = new UserOTP();
                    newOTP.setEmail(request.getEmail().trim());
                    newOTP.setOtp(otp);
                    newOTP.setExpiredDate(new Timestamp(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)));
                    userOTPRepository.save(newOTP);
                    //send OTP to device for verify OTP
                    sendOptToMail(request.getEmail().trim(), otp);

                    log.error("[ERROR] [UserServiceImp] [authenticate] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_VERIFY);
                    return new BaseResponse<>().error(MessageUnit.USER_VERIFY, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_VERIFY, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_VERIFY, null);
                }
            } else {
                log.error("[ERROR] [UserServiceImp] [authenticate] " + request.getEmail() + " : " + "chưa được đăng kí");
                return new BaseResponse<>().error(MessageUnit.USER_NO_REGISTER, MessageUnit.MESSAGE_VI_USER_NO_REGISTER, MessageUnit.MESSAGE_EN_USER_NO_REGISTER, null);
            }
            final UserDetails userDetails = jwtUserDetailsService.loadUserByUsername(request.getEmail());
            final String token = jwtTokenUtil.generateToken(userDetails, String.valueOf(users.getIsAdmin()));
            final String expiredToken = String.valueOf(jwtTokenUtil.getExpirationDateFromToken(token).getTime());

            return new BaseResponse<>().success(new JwtResponse(users.getEmail(), token, expiredToken));

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [authenticate] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
            return new BaseResponse<>().error(MessageUnit.USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
        }
    }

    @Override
    public BaseResponse<?> authenticateAdmin(JWTAdminRequest request) {
        try {
            User users = repository.getAuthenticateAdmin(request.getEmail().trim(), request.getPassword().trim(), request.getIsAdmin());
            final UserDetails userDetails = jwtUserDetailsService.loadUserByUsername(request.getEmail());
            final String token = jwtTokenUtil.generateToken(userDetails, String.valueOf(users.getIsAdmin()));
            final String expiredToken = String.valueOf(jwtTokenUtil.getExpirationDateFromToken(token).getTime());

            return new BaseResponse<>().success(new JwtResponse(users.getEmail(), token, expiredToken));

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [authenticateAdmin] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
            return new BaseResponse<>().error(MessageUnit.USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
        }
    }

    @Override
    public BaseResponse<?> verifyOTP(VerifyOTPRequest request) {

        //Check user ton tai trong db khong
        User isCheckUserExits = repository.findByEmail(request.getEmail().trim());
        if (Objects.isNull(isCheckUserExits)) {
            log.error("[ERROR] [UserServiceImp] [verifyOTP] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
            return new BaseResponse<>().error(MessageUnit.USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
        }
        // xac thuc OTP
        UserOTP userOTP = userOTPRepository.getUserOTPExpiredDate(request.getEmail().trim(), request.getOtp().trim());
        if (Objects.isNull(userOTP)) {
            log.error("[ERROR] [UserServiceImp] [verifyOTP] " + " OTP nhập sai");
            return new BaseResponse<>().error(MessageUnit.OTP_WRONG, MessageUnit.MESSAGE_VI_OTP_WRONG, MessageUnit.MESSAGE_EN_OTP_WRONG, null);
        }
        if (userOTP.getExpiredDate().compareTo(Timestamp.from(Instant.now())) < 0) {
            log.error("[ERROR] [UserServiceImp] [verifyOTP] " + request.getEmail() + " : " + request.getOtp() + " " + MessageUnit.MESSAGE_VI_OTP_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.OTP_EXPIRED, MessageUnit.MESSAGE_VI_OTP_EXPIRED, MessageUnit.MESSAGE_EN_OTP_EXPIRED, null);
        }
        //update OTP hết hạn
        userOTP.setExpiredDate(new Timestamp(System.currentTimeMillis()));
        userOTPRepository.save(userOTP);


        //verify thành công lưu vào db xác thực
        try {
            // CHeck trong bảng ib xem đã chưa

            if (Objects.isNull(isCheckUserExits.getUserIb())) {
                UUID uuidIb = UUID.randomUUID();
                isCheckUserExits.setUserIb(uuidIb);
                IB idParent = new IB();
                User user = repository.getIdParent();
                idParent.setIdParent(user.getId());
                idParent.setUserId(uuidIb);
                idParent.setLevel(1);
                ibRegisterRepository.save(idParent);
            }

            isCheckUserExits.setVerifyOTP(new Timestamp(System.currentTimeMillis()));
            isCheckUserExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            repository.save(isCheckUserExits);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [verifyOTP]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

        // GEN tOKEN
        final UserDetails userDetails = jwtUserDetailsService.loadUserByUsername(request.getEmail());
        final String token = jwtTokenUtil.generateToken(userDetails, String.valueOf(isCheckUserExits.getIsAdmin()));
        final String expiredToken = String.valueOf(jwtTokenUtil.getExpirationDateFromToken(token).getTime());

        return new BaseResponse<>().success(new JwtResponse(isCheckUserExits.getEmail(), token, expiredToken));
    }

    @Override
    public BaseResponse<?> resendOTP(String email) {
        try {
            //Update OTp cũ thành hết hạn
            List<UserOTP> listOTPNoExpiredDate = userOTPRepository.getListOTPNoExpiredDate(email);
            listOTPNoExpiredDate.forEach(m -> m.setExpiredDate(new Timestamp(System.currentTimeMillis())));
            userOTPRepository.saveAll(listOTPNoExpiredDate);
            //Save OTP
            String otp = MailUtil.generateOTP();
            UserOTP newOTP = new UserOTP();
            newOTP.setEmail(email.trim());
            newOTP.setOtp(otp);
            newOTP.setExpiredDate(new Timestamp(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)));
            userOTPRepository.save(newOTP);
            //send OTP to device for verify OTP
            sendOptToMail(email.trim(), otp);
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [resendOTP]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> verifyToken(HttpServletRequest request) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [verifyToken] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            //Giải mã token va truy van tai khoan
            User user = repository.findByEmail(jwtTokenUtil.decodeToken(token));
            UserProfileResponsive userProfile = new UserProfileResponsive();
            userProfile.setName(user.getName());
            userProfile.setEmail(user.getEmail());
            userProfile.setPhoneNumber(user.getPhoneNumber());
            userProfile.setRequestIb(user.getRequestIb().getType());
            userProfile.setCreatedDate(user.getCreatedDate());
            return new BaseResponse<>().success(userProfile);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [verifyToken]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<?> forgotPassword(String email) {
        //Check user ton tai trong db khong
        User isCheckUserExits = repository.findByEmail(email.trim());
        if (Objects.isNull(isCheckUserExits)) {
            log.error("[ERROR] [UserServiceImp] [forgotPassword] " + email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT);
            return new BaseResponse<>().error(MessageUnit.USER_FORGOT, email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT, email + " : " + MessageUnit.MESSAGE_EN_USER_FORGOT, null);
        }
        //nếu chưa tồn tài thì gửi otp
        //Save OTP
        String otp = MailUtil.generateOTP();
        UserOTP newOTP = new UserOTP();
        newOTP.setEmail(email.trim());
        newOTP.setOtp(otp);
        newOTP.setExpiredDate(new Timestamp(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)));
        userOTPRepository.save(newOTP);
        //send OTP to device for verify OTP
        sendOptToMail(email.trim(), otp);
        return new BaseResponse<>().success();
    }

    @Override
    public BaseResponse<?> changePassword(ChangePasswordRequest request, HttpServletRequest httpServletRequest) {
        if (!ValidateRequest.isNotEmpty(request.getPassword())) {
            log.error("[ERROR] [UserServiceImp] [changePassword] " + request.getPassword() + " : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, request.getPassword() + " : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, request.getPassword() + " : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.error("[ERROR] [UserServiceImp] [changePassword] " + request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS);
            return new BaseResponse<>().error(MessageUnit.NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_EN_NO_MATCHING_FIELDS, null);
        }
        if (MessageUnit.CHANGE_PASSWORD.equals(request.getType().toUpperCase()) || MessageUnit.FORGOT_PASSWORD.equals(request.getType().toUpperCase())) {
            String token = httpServletRequest.getHeader("Authorization").substring(7);
            //checkToken đã hết hạn chưa?
            try {
                jwtTokenUtil.isTokenExpired(token);
            } catch (Exception e) {
                log.error("[ERROR] [UserServiceImp] [verifyToken] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
                return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
            }

            try {
                String email = jwtTokenUtil.decodeToken(token);
                //Check user ton tai trong db khong
                User userUpdate = repository.findByEmail(email);
                if (Objects.isNull(userUpdate)) {
                    log.error("[ERROR] [UserServiceImp] [changePassword] " + email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT);
                    return new BaseResponse<>().error(MessageUnit.USER_FORGOT, email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT, email + " : " + MessageUnit.MESSAGE_EN_USER_FORGOT, null);
                }

                if (MessageUnit.CHANGE_PASSWORD.equals(request.getType().toUpperCase())) {
                    if (!userUpdate.getPassword().equals(request.getCurrentPassword())) {
                        log.error("[ERROR] [UserServiceImp] [changePassword] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS_WRONG_PASS);
                        return new BaseResponse<>().error(MessageUnit.USER_EXITS_WRONG_PASS, MessageUnit.MESSAGE_VI_USER_EXITS_WRONG_PASS, MessageUnit.MESSAGE_EN_USER_EXITS_WRONG_PASS, null);
                    }
                }

                //update password in db
                userUpdate.setPassword(request.getPassword());
                userUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                repository.save(userUpdate);
                // GEN TOKEN
                final UserDetails userDetails = jwtUserDetailsService.loadUserByUsername(email);
                final String tokenGen = jwtTokenUtil.generateToken(userDetails, String.valueOf(userUpdate.getIsAdmin()));
                final String expiredToken = String.valueOf(jwtTokenUtil.getExpirationDateFromToken(tokenGen).getTime());

                return new BaseResponse<>().success(new JwtResponse(userUpdate.getEmail(), tokenGen, expiredToken));
            } catch (Exception e) {
                log.error("[ERROR] [UserServiceImp] [changePassword]: " + e.getMessage());
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

        }
        log.error("[ERROR] [UserServiceImp] [changePassword] " + "Type không tồn tại");
        return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);


    }

    @Override
    public BaseResponse<UserProfile> updateUserProfile(UserProfileRequest request, HttpServletRequest httpServletRequest) {
        String token = httpServletRequest.getHeader("Authorization").substring(7);
        //checkToken đã hết hạn chưa?
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [verifyToken] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        //Get User
        String email = jwtTokenUtil.decodeToken(token);
        User userUpdate = repository.findByEmail(email.trim());

        //validate
        if (!ValidateRequest.isNotEmpty(request.getCountry())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "Country : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Quốc gia : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Country : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!ValidateRequest.isNotEmpty(request.getCity())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "City : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Thành phố : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "City : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!ValidateRequest.isNotEmpty(request.getDistrict())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "District: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Vùng : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "State : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getAddress())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "Address : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Địa chỉ : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Address : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIdentifyNumber())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "Identity Number : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Số GTTT : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Identity Number : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIssuePlace())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "Issue Place : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Nơi cấp : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Issue Place : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIssueDate().toString())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "Issue Date : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Ngày cấp : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Issue Date : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getBehideIdentityImage()) || !ValidateRequest.isNotEmpty(request.getFrontIdentityImage())) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile] " + "Image Identify : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Ảnh GTTT: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Image Identify : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        try {
            //Nếu danh sách có giấy tờ tùy thân đã được xác nhận thì không được EKYC nữa
            UserProfile userProfileApprove = userProfileRepository.getUserProfile(userUpdate.getId(), UserProfilEnum.APPROVE);
            if (Objects.nonNull(userProfileApprove)) {
                log.info("[INFO] [UserServiceImp] [updateUserProfile] : Tài khoản " + email + " đã ekyc !!");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Nếu danh sách có giấy tờ tùy thân đang trong trạng thái chờ duyệt thì không được cập nhật nữa
            UserProfile userProfilePending = userProfileRepository.getUserProfile(userUpdate.getId(), UserProfilEnum.PENDING);
            if (Objects.nonNull(userProfilePending)) {
                log.info("[INFO] [UserServiceImp] [updateUserProfile] : Tài khoản " + email + " đang chờ phê duyệt!!");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }
            //Nếu danh sách có giấy tờ tùy thân có trạng thái từ chối thì thì cập nhật tạo bản ghi mới

            // UserProfile userProfileUpdate = userProfileRepository.getUserProfile(userUpdate.getId(), UserProfilEnum.REJECT);
            //    if (userProfileRepository.getListAllUserProfile(userUpdate.getId()).isEmpty()) {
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
            userProfile.setVerifyIdentity(UserProfilEnum.PENDING);
            userProfile.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            userProfile.setUpdatedDate(new Timestamp(System.currentTimeMillis()));

            userProfileRepository.saveAndFlush(userProfile);
            log.info("[INFO] [UserServiceImp] [updateUserProfile] : updated success!! " + userUpdate.getEmail());
            //Add Thông tin bank
            List<BankAccount> listBankAcct = new ArrayList<>();

            if (!request.getBankAccountLists().isEmpty()) {
                request.getBankAccountLists().forEach(
                        bankAcct -> {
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
                        }
                );
            }
            if (!request.getUsdtAccountLists().isEmpty()) {
                request.getUsdtAccountLists().forEach(
                        bankAcct -> {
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
                        }
                );
            }
            if (!listBankAcct.isEmpty()) {
                listBankAcct.forEach(bankAccount -> bankAccount.setUser(userUpdate));
                bankAccountRepository.saveAllAndFlush(listBankAcct);
                log.info("[INFO] [UserServiceImp] [updateUserProfile] :bankAccount updated !! ");
            }

//                UserProfile result = userProfileRepository.getUserProfile(userUpdate.getId(), UserProfilEnum.PENDING);
            Set<UserProfile> userProfiles = new HashSet<>();
            userProfiles.add(userProfile);
            userUpdate.setUserProfile(userProfiles);
            return new BaseResponse<>().success(userUpdate);
            //     }

            //  return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [updateUserProfile]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }

    }

    @Override
    public BaseResponse<LinkedList<UserProfile>> getListCustomerDetail() {
        try {
            LinkedList<UserProfile> listUserProfile = userProfileRepository.getListUserProfilePending();
            if (!listUserProfile.isEmpty()) {
                log.info("[INFO] [UserServiceImp] [getListCustomerDetail] : Lấy danh sách thành công danh sách tài khoản!!");
                return new BaseResponse<>().success(listUserProfile);
            } else {
                log.error("[ERROR] [UserServiceImp] [getListCustomerDetail]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListCustomerDetail]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }

    }

    @Override
    public BaseResponse<?> verifyEkyc(VerifyEkycRequest request) {
        try {
            UserProfile userProfile = userProfileRepository.getUserProfileID(UUID.fromString(request.getUserProfileId()));
            if (Objects.isNull(userProfile)) {
                log.error("[ERROR] [UserServiceImp] [verifyEkyc]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
            //update verify EKYC thanh cong
            userProfile.setVerifyIdentity(UserProfilEnum.APPROVE);
            userProfile.setCreatedDate(userProfile.getCreatedDate());
            userProfile.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            userProfileRepository.save(userProfile);
            log.info("[INFO] [UserServiceImp] [verifyEkyc] : update verify EKYC success!!");
            return new BaseResponse<>().success();
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [verifyEkyc]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }
    }

    @Override
    public BaseResponse<UserDetailResponse> getUserDetail(HttpServletRequest request) {

        String token = request.getHeader("Authorization").substring(7);
        //checkToken đã hết hạn chưa?
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getUserDetail] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            String email = jwtTokenUtil.decodeToken(token);
            User userDetail = repository.findByEmail(email);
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
            if (!userProfileList.isEmpty()) {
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
                List<AccountTransaction> list = userDetail.getAccountTransactions().stream().sorted(Comparator.comparing(AccountTransaction::getCreatedDate)).collect(Collectors.toList());
                list.forEach(accountTransaction -> {
                    UserDetailResponse.TransactionAccount account = new UserDetailResponse.TransactionAccount();
                    account.setId(accountTransaction.getId());
                    account.setTransactionAccount(accountTransaction.getTransactionAccount());
                    account.setCurrency(String.valueOf(accountTransaction.getCurrency()));
                    account.setBalance(accountTransaction.getBalance());
                    account.setLeverageCode(accountTransaction.getLeverageCode());
                    account.setRequestMaster(String.valueOf(accountTransaction.getRequestMaster()));
                    account.setCreatedDate(String.valueOf(accountTransaction.getCreatedDate()));
                    account.setUpdatedDate(String.valueOf(accountTransaction.getUpdatedDate()));
                    account.setEquity(accountTransaction.getEquity());
                    account.setMargin(accountTransaction.getMargin());
                    account.setCredit(accountTransaction.getCredit());
                    account.setForWithdrawal(accountTransaction.getForWithdrawal());
                    account.setGroupName(accountTransaction.getGroup().getGroupName());
                    account.setGroupType(String.valueOf(accountTransaction.getGroup().getType()));
                    account.setGroupIcon(accountTransaction.getGroup().getIcon());
                    Pageable pageable = PageRequest.of(0, 3);
                    List<TransactionRequest> lastPayment = transactionRequestRepository.getLastPayment(accountTransaction.getId(), pageable);
                    List<UserDetailResponse.Payment> paymentList = new ArrayList<>();
                    if (!lastPayment.isEmpty()) {

                        lastPayment.forEach(m -> {
                            String amount = "";
                            String paymentContextVi = "";
                            String paymentContextEn = "";
                            if (TransactionHistoryEnum.DEPOSIT.equals(m.getTransactionType())) {
                                paymentContextVi = MessageUnit.PAYMENT_DEPOSIT_VI;
                                paymentContextEn = MessageUnit.PAYMENT_DEPOSIT_EN;
                                amount = "+" + String.valueOf(m.getAmount());
                            } else {
                                paymentContextVi = MessageUnit.PAYMENT_WITHDRAW_VI;
                                paymentContextEn = MessageUnit.PAYMENT_WITHDRAW_EN;
                                amount = "-" + String.valueOf(m.getAmount());
                            }
                            UserDetailResponse.Payment payment1 = new UserDetailResponse.Payment(paymentContextVi + " " + m.getType().getType().toLowerCase(), paymentContextEn + " " + m.getType().getType().toLowerCase(), DateUtils.convertTimestampToDate(m.getCreatedDate(), MessageUnit.FORMAT_DATE), amount, AccountTransactionEnum.USD.getType());
                            paymentList.add(payment1);

                        });
                        account.setPayments(paymentList);
                    }
                    // lấy các thông tin trên Redis
//                    if(redisService.containKey(String.valueOf(accountTransaction.getId()))){
//                        TotalBalance totalBalance = redisService.getBalanceAccountTransaction(String.valueOf(accountTransaction.getId()));
//                        account.setMargin(totalBalance.getMargin());
//                        account.setEquity(totalBalance.getEquity());
//                        account.setCredit(totalBalance.getCredit());
//                        account.setForWithdrawal(totalBalance.getFreeFunds());
//                    }
                    accounts.add(account);
                });
                result.setTransactionAccounts(accounts);
                //add ExchangeRate
                CurrencyAdmin exchangeRate = currencyAdminRepository.getCurrencyAdminIdByType(AccountTransactionEnum.USD.getType());
                if (Objects.nonNull(exchangeRate)) {
                    result.setExchangeRate(Double.parseDouble(exchangeRate.getAmount()));
                }
            }

            return new BaseResponse<>().success(result);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getUserDetail]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }


    }

    @Override
    public BaseResponse<?> addBankAccount(BankAccountRequest request, HttpServletRequest requestHeader) {
        //  Account number validate
        if (ValidateRequest.validateAccountNumber(request.getAccountNumber())) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + request.getAccountNumber() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getAccountNumber() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getAccountNumber() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getBankName())) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + "BankName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên ngân hàng: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Bank name : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getAccountName())) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + "AccountName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên tài khoản: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Account name : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getAccountNumber())) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + "AccountNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Số tài khoản: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Account number : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getConfirmAccountNumber())) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + "ConfirmAccountNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Xác nhận tài khoản: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Confirm account : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        // validate Confirm
        if (!request.getAccountNumber().equals(request.getConfirmAccountNumber())) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + request.getAccountNumber() + "," + request.getConfirmAccountNumber() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS);
            return new BaseResponse<>().error(MessageUnit.NO_MATCHING_FIELDS, request.getAccountNumber() + "," + request.getConfirmAccountNumber() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS, request.getAccountNumber() + "," + request.getConfirmAccountNumber() + " : " + MessageUnit.MESSAGE_EN_NO_MATCHING_FIELDS, null);
        }
        String token = requestHeader.getHeader("Authorization").substring(7);
        //checkToken đã hết hạn chưa?
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        //Check user ton tai trong db khong
        String email = jwtTokenUtil.decodeToken(token);
        User isCheckUserExits = repository.findByEmail(email.trim());
        if (Objects.isNull(isCheckUserExits)) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount] " + email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT);
            return new BaseResponse<>().error(MessageUnit.USER_FORGOT, email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT, email + " : " + MessageUnit.MESSAGE_EN_USER_FORGOT, null);
        }
        try {
            BankAccount bankAccount = new BankAccount();
            bankAccount.setBankName(request.getBankName());
            bankAccount.setAccountName(request.getAccountName());
            bankAccount.setAccountNumber(request.getAccountNumber());
            bankAccount.setUser(isCheckUserExits);
            bankAccount.setTypeBankAccount(BankAccountEnum.BANK);
            bankAccount.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            bankAccountRepository.save(bankAccount);
            return new BaseResponse<>().success(bankAccount);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [addBankAccount]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> addUsdtAccount(UsdtAccountRequest request, HttpServletRequest requestHeader) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getAddressDigitalCurrency())) {
            log.error("[ERROR] [UserServiceImp] [addUsdtAccount] " + "AddressDigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Địa chỉ tiền tệ kỹ thuật số: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Address digital currency : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getNetworkDigitalCurrency())) {
            log.error("[ERROR] [UserServiceImp] [addUsdtAccount] " + "NetworkDigitalCurrency: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mạng tiền tệ kỹ thuật số: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Network Digital Currency : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getQrCodeDigital())) {
            log.error("[ERROR] [UserServiceImp] [addUsdtAccount] " + "QrCodeDigital: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mã QR tiền kỹ thuật số: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "QrCode Digital : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        String token = requestHeader.getHeader("Authorization").substring(7);
        //checkToken đã hết hạn chưa?
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [addUsdtAccount] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        //Check user ton tai trong db khong
        String email = jwtTokenUtil.decodeToken(token);
        User isCheckUserExits = repository.findByEmail(email.trim());
        if (Objects.isNull(isCheckUserExits)) {
            log.error("[ERROR] [UserServiceImp] [addUsdtAccount] " + email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT);
            return new BaseResponse<>().error(MessageUnit.USER_FORGOT, email + " : " + MessageUnit.MESSAGE_VI_USER_FORGOT, email + " : " + MessageUnit.MESSAGE_EN_USER_FORGOT, null);
        }
        try {
            BankAccount usdtAccount = new BankAccount();
            usdtAccount.setAddressDigitalCurrency(request.getAddressDigitalCurrency());
            usdtAccount.setNetworkDigitalCurrency(request.getNetworkDigitalCurrency());
            usdtAccount.setQrCodeDigital(request.getQrCodeDigital());
            usdtAccount.setUser(isCheckUserExits);
            usdtAccount.setTypeBankAccount(BankAccountEnum.USDT);
            usdtAccount.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            bankAccountRepository.save(usdtAccount);
            return new BaseResponse<>().success(usdtAccount);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [addUsdtAccount]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> uploadAvatar(UploadAvatarRequest request, HttpServletRequest requestHeader) {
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
            isCheckUserExits.setLinkAvatar(request.getUrl());
            isCheckUserExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            repository.save(isCheckUserExits);
            return new BaseResponse<>().success();

        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [addAccountTransaction]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getGroupSymbol() {
        try {

            ArrayList<GroupSymbol> groupSymbolList = (ArrayList<GroupSymbol>) groupSymbolRepository.findAll();

            if (!groupSymbolList.isEmpty()) {
                log.info("[INFO] [UserServiceImp] [getGroupSymbol] : Lấy danh sách thành công!!");

                return new BaseResponse<>().success(groupSymbolList);
            } else {
                log.error("[ERROR] [UserServiceImp] [getGroupSymbol]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getGroupSymbol]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);

        }
    }

    @Override
    public BaseResponse<?> sendContact(SendContactRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getName())) {
            log.error("[ERROR] [UserServiceImp] [sendContact] " + "Name: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Name : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getEmail())) {
            log.error("[ERROR] [UserServiceImp] [sendContact] " + "Email: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Email: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Email : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getMessage())) {
            log.error("[ERROR] [UserServiceImp] [sendContact] " + "Nội dung: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Message: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Message : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        //validate request
        if (!ValidateRequest.validateEmail(request.getEmail())) {
            log.error("[ERROR] [UserServiceImp] [sendContact] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }

        try {
            SendContact sendContact = new SendContact();
            sendContact.setName(request.getName());
            sendContact.setEmail(request.getEmail());
            sendContact.setMessage(request.getMessage());
            sendContact.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            sendContactRepository.save(sendContact);
            return new BaseResponse<>().success(sendContact);
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [sendContact]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> requestMaster(AccountTransactionRequest request, HttpServletRequest requestHeader) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [requestMaster] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [requestMaster] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            AccountTransaction accountTransactionUpdate = accountTransactionRepository.isCheckAccountExits(UUID.fromString(request.getTransTranId()), isCheckUserExits.getId());

            if (Objects.isNull(accountTransactionUpdate)) {
                log.error("[ERROR] [UserServiceImp] [requestMaster] " + request.getTransTranId() + " : " + MessageUnit.NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.NOT_FOUND_ACCT_TRAN_ID, request.getGroupId() + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID, request.getTransTranId() + " : " + MessageUnit.MESSAGE_EN_NOT_FOUND_ACCT_TRAN_ID, null);
            }

            if (RequestMasterEnum.REQUEST.getType().equalsIgnoreCase(String.valueOf(accountTransactionUpdate.getRequestMaster()))) {
                log.error("[ERROR] [UserServiceImp] [requestMaster] " + "RequestMaster: " + MessageUnit.MESSAGE_VI_INVALID_REQUEST_MASTER);
                return new BaseResponse<>().error(MessageUnit.INVALID_REQUEST_MASTER, "RequestMaster: " + MessageUnit.MESSAGE_VI_INVALID_REQUEST_MASTER, "RequestMaster : " + MessageUnit.MESSAGE_EN_INVALID_REQUEST_MASTER, null);
            }

            if (RequestMasterEnum.SUCCESS.getType().equalsIgnoreCase(String.valueOf(accountTransactionUpdate.getRequestMaster()))) {
                log.error("[ERROR] [UserServiceImp] [requestMaster] " + "RequestMaster: " + MessageUnit.MESSAGE_VI_ACCOUNT_WAS_MASTER);
                return new BaseResponse<>().error(MessageUnit.ACCOUNT_WAS_MASTER, "RequestMaster: " + MessageUnit.MESSAGE_VI_ACCOUNT_WAS_MASTER, "RequestMaster : " + MessageUnit.MESSAGE_EN_ACCOUNT_WAS_MASTER, null);
            }

            AccountTransaction checkGroupAccount = accountTransactionRepository.checkLiveGroupByTransId(UUID.fromString(request.getTransTranId()));
            if (Objects.isNull(checkGroupAccount)) {
                log.error("[ERROR] [UserServiceImp] [requestMaster] " + request.getTransTranId() + " : " + MessageUnit.MESSAGE_VI_INVALID_GROUP);
                return new BaseResponse<>().error(MessageUnit.INVALID_GROUP, request.getGroupId() + " : " + MessageUnit.MESSAGE_VI_INVALID_GROUP, request.getTransTranId() + " : " + MessageUnit.MESSAGE_EN_INVALID_GROUP, null);
            }

            accountTransactionUpdate.setRequestMaster(RequestMasterEnum.valueOf(RequestMasterEnum.REQUEST.getType()));
            accountTransactionUpdate.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
            accountTransactionRepository.saveAndFlush(accountTransactionUpdate);
            return new BaseResponse<>().success();

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [requestMaster]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<Page<LinkedList<PageResponse>>> getMasterRequest(Integer pageNumber, Integer pageSize) {
        try {
            PageResponse pageResponse = new PageResponse();
            pageResponse.setTotal(accountTransactionRepository.countListMasterApprove());
            pageResponse.setSize(pageSize);
            pageResponse.setPage(pageNumber);

            Pageable pageable = PageRequest.of(pageNumber, pageSize);
            List<AccountTransaction> listRequestDetail = accountTransactionRepository.getListMasterApprove(pageable);

            if (listRequestDetail.isEmpty()) {
                log.error("[ERROR] [UserServiceImp] [getMasterRequest]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

            List<MasterRequestResponse> masterRequestResponses = new ArrayList<>();
            for (AccountTransaction accountTransaction : listRequestDetail) {
                MasterRequestResponse masterRequestResponse = new MasterRequestResponse();
                List<Map<String, Double>> profitDate = new ArrayList<>();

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

                List<Object[]> resultList = reportProfitRepository.findDateAndProfitByTransId(accountTransaction.getId(), configurationDateRequest);
                double averageMonthlyProfit = 0.0;
                int count = 0;
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

                if (Objects.nonNull(resultList)) {
                    for (Object[] result : resultList) {
                        Date date = (Date) result[0];
                        Double profitDay = (Double) result[1];

                        Map<String, Double> profitDateMap = new HashMap<>();
                        profitDateMap.put(dateFormat.format(date), profitDay);
                        profitDate.add(profitDateMap);
                        averageMonthlyProfit += profitDay;
                        count++;
                    }
                }
                if (profitDate.isEmpty()) {
                    masterRequestResponse.setProfitMonthly(0.0);
                } else {
                    masterRequestResponse.setProfitMonthly(averageMonthlyProfit / count);
                }

                LocalDate currentDate = LocalDate.now();
                for (int i = 0; i < configurationDateRequest; i++) {
                    Map<String, Double> dailyData = new HashMap<>();
                    LocalDate date = currentDate.minusDays(i);
                    String formattedDate = dateFormat.format(java.sql.Date.valueOf(date));
                    if (!hasValueForDate(profitDate, formattedDate)) {
                        dailyData.put(formattedDate, 0.0);
                        profitDate.add(dailyData);
                    }
                }

                masterRequestResponse.setProfitDate(profitDate);
                masterRequestResponses.add(masterRequestResponse);
            }

            pageResponse.setList(masterRequestResponses);

            return new BaseResponse<>().success(pageResponse);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getMasterRequest]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    private boolean hasValueForDate(List<Map<String, Double>> profitDate, String date) {
        for (Map<String, Double> dailyData : profitDate) {
            if (dailyData.containsKey(date)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public BaseResponse<?> getListGroupMapSymbol(HttpServletRequest request, UUID accountTransactionId) {
        String token = request.getHeader("Authorization").substring(7);
        //checkToken đã hết hạn chưa?
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListGroupMapSymbol] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getListAccount] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(accountTransactionId, isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [searchSymbolById] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            String dataSymbol = tcmarketParamRepository.getValueMapGroupSymbol();
            String getJsonSymbolFavourite = "SELECT get_symbol_favourite_by_tran_id('" + accountTransactionId + "')";
            String resultSymbolFavourite = String.valueOf(jdbcTemplate.queryForObject(getJsonSymbolFavourite, Object.class));
            if (resultSymbolFavourite == MessageUnit.NULL_STRING) {
                resultSymbolFavourite = MessageUnit.JSON_NULL_ARRAY;
            }

            JSONArray jsonSymbolFavourite = new JSONArray(resultSymbolFavourite);
            JSONObject jsonObject = new JSONObject(dataSymbol);

            Map<String, String> dataMap = getAllStringData();
            JSONObject jsonRedis = mapToJsonObject(dataMap);

            JSONArray data = jsonObject.getJSONArray(MessageUnit.FIELD_GROUPS_JSON);
            for (int i = 0; i < data.length(); i++) {
                JSONObject group = data.getJSONObject(i);

                String groupName = group.getString(MessageUnit.FIELD_GROUP_JSON);
                JSONArray listSymbol = group.getJSONArray(MessageUnit.FIELD_LIST_SYMBOL_JSON);

                for (int j = 0; j < listSymbol.length(); j++) {
                    JSONObject symbolInfo = listSymbol.getJSONObject(j);
                    String exchange = symbolInfo.getString(MessageUnit.FIELD_EXCHANGE_JSON);
                    String symbol = symbolInfo.getString(MessageUnit.FIELD_SYMBOL_JSON);

                    String keyInJsonBid = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_BID_JSON;
                    String keyInJsonChp = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_CHP_JSON;
                    String keyInJsonSpread = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_SPREAD_JSON;

                    double noneValue = 0.0;

                    if (jsonRedis.has(keyInJsonBid) && jsonRedis.has(keyInJsonSpread)) {
                        String bidValue = jsonRedis.getString(keyInJsonBid);
                        String spreadValue = jsonRedis.getString(keyInJsonSpread);
                        double doubleBidValue = Double.parseDouble(bidValue);
                        double spreadRandom = Double.parseDouble(spreadValue);
                        double doubleAskValue = doubleBidValue + spreadRandom;
                        symbolInfo.put(MessageUnit.FIELD_BID_JSON, doubleBidValue);
                        symbolInfo.put(MessageUnit.FIELD_ASK_JSON, doubleAskValue);
                        symbolInfo.put(MessageUnit.FIELD_SPREAD_JSON, spreadRandom);
                    } else {
                        symbolInfo.put(MessageUnit.FIELD_BID_JSON, noneValue);
                        symbolInfo.put(MessageUnit.FIELD_ASK_JSON, noneValue);
                        symbolInfo.put(MessageUnit.FIELD_SPREAD_JSON, noneValue);
                    }
                    if (jsonRedis.has(keyInJsonChp)) {
                        String chpValue = jsonRedis.getString(keyInJsonChp);
                        double doubleChpValue = Double.parseDouble(chpValue);
                        symbolInfo.put(MessageUnit.FIELD_CHP_JSON, doubleChpValue);
                    } else {
                        symbolInfo.put(MessageUnit.FIELD_CHP_JSON, noneValue);
                    }

                    String symbolId = symbolInfo.getString(MessageUnit.FIELD_ID_JSON);
                    boolean foundInData2 = false;
                    for (int k = 0; k < jsonSymbolFavourite.length(); k++) {
                        JSONObject data2Symbol = jsonSymbolFavourite.getJSONObject(k);
                        String data2SymbolId = data2Symbol.getString(MessageUnit.FIELD_ID_JSON);
                        if (symbolId.equals(data2SymbolId)) {
                            symbolInfo.put(MessageUnit.FIELD_SYMBOL_FAVOURITE_JSON, 1);
                            foundInData2 = true;
                            break;
                        }
                    }

                    if (!foundInData2) {
                        symbolInfo.put(MessageUnit.FIELD_SYMBOL_FAVOURITE_JSON, 0);
                    }
                }
            }
            String jsonString = jsonObject.toString();
            Gson gson = new Gson();
            Object convertJSON = gson.fromJson(jsonString, Object.class);

            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListGroupMapSymbol]: " + e.getMessage());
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
        Set<String> keys = stringRedisTemplate.keys("TCMARKET:*");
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
    public BaseResponse<?> getListAccountInternalTransfer(UUID id, HttpServletRequest requestHeader) {
        String token = requestHeader.getHeader("Authorization").substring(7);
        //checkToken đã hết hạn chưa?
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListAccount] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getListAccount] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

//          Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(id, isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [getListAccount] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            UUID userId = isCheckUserExits.getId();
            List<AccountTransaction> accountTransactions = accountTransactionRepository.getListAccountForUser(id, userId);
            if (!accountTransactions.isEmpty()) {
                log.info("[INFO] [UserServiceImp] [getListAccount] : Lấy danh sách thành công!!");
                return new BaseResponse<>().success(accountTransactions);
            } else {
                log.error("[ERROR] [UserServiceImp] [getListAccount]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListAccount]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<List<PaymentMethod>> getListPaymentMethod() {
        try {
            List<PaymentMethod> paymentMethodList = paymentMethodRepository.findAll();
            if (!paymentMethodList.isEmpty()) {
                log.info("[INFO] [UserServiceImp] [getListPaymentMethod] : Lấy danh sách phương thức thanh toán thành công!!");
                return new BaseResponse<>().success(paymentMethodList);
            } else {
                log.error("[ERROR] [UserServiceImp] [getListPaymentMethod]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListPaymentMethod]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getAccountTransactionById(UUID id, HttpServletRequest requestHeader) {
        String token = requestHeader.getHeader("Authorization").substring(7);
        //checkToken đã hết hạn chưa?
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListAccount] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getListAccount] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }


            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(id, isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [getListAccount] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            UUID userId = isCheckUserExits.getId();
            Optional<AccountTransaction> accountTransactions = accountTransactionRepository.findById(id);

            if (accountTransactions.isPresent()) {
                AccountTransactionDetailResponse accountTransactionDetailResponse = new AccountTransactionDetailResponse();

                accountTransactionDetailResponse.setId(accountTransactions.get().getId());
                accountTransactionDetailResponse.setTransactionAccount(accountTransactions.get().getTransactionAccount());
                accountTransactionDetailResponse.setCurrency(accountTransactions.get().getCurrency().getType());
                accountTransactionDetailResponse.setBalance(accountTransactions.get().getBalance());
                accountTransactionDetailResponse.setLeverageCode(accountTransactions.get().getLeverageCode());
                accountTransactionDetailResponse.setRequestMaster(accountTransactions.get().getRequestMaster().getType());
                accountTransactionDetailResponse.setCreatedDate(DateUtils.convertTimestampToDate(accountTransactions.get().getCreatedDate(), MessageUnit.FORMAT_DATE));
                if (accountTransactions.get().getUpdatedDate() != null) {
                    accountTransactionDetailResponse.setUpdatedDate(DateUtils.convertTimestampToDate(accountTransactions.get().getUpdatedDate(), MessageUnit.FORMAT_DATE));
                }
//                accountTransactionDetailResponse.setEquity(accountTransactions.get().getEquity());
//                accountTransactionDetailResponse.setMargin(accountTransactions.get().getMargin());
//                accountTransactionDetailResponse.setCredit(accountTransactions.get().getCredit());
//                accountTransactionDetailResponse.setForWithdrawal(accountTransactions.get().getForWithdrawal());
                //Truy van group
                Optional<Group> groupOptional = groupRepository.findById(accountTransactions.get().getGroup().getId());
                if (groupOptional.isPresent()) {
                    accountTransactionDetailResponse.setType(groupOptional.get().getType().getStatus());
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
                log.info("[INFO] [UserServiceImp] [getListAccount] : Lấy thông tin thành công!!");
                return new BaseResponse<>().success(accountTransactionDetailResponse);
            } else {
                log.error("[ERROR] [UserServiceImp] [getListAccount]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListAccount]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> addSymbolFavourites(SymbolFavouritesRequest request, HttpServletRequest requestHeader) {

        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [addSymbolFavourites] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        // Check user ton tai trong db khong
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [addSymbolFavourites] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(request.getTransId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [getListAccount] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            // Check symbolId co ton tai khong
            Optional<Symbol> isCheckSymbolIdExist = symbolRepository.findById(UUID.fromString(String.valueOf(request.getSymbolId())));
            if (!isCheckSymbolIdExist.isPresent()) {
                log.error("[ERROR] [UserServiceImp] [addSymbolFavourites] " + request.getSymbolId() + " : Symbol id không tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            // check symbol ton tai trong bang SymbolFavourites theo tranId thi bao loi
            Optional<SymbolFavourites> checkSymbolIsSaved = Optional.ofNullable(symbolFavouritesRepository.checkSymbolIsSaved(request.getTransId(), request.getSymbolId()));
            if (checkSymbolIsSaved.isPresent()) {
                log.error("[ERROR] [UserServiceImp] [addSymbolFavourites] " + request.getSymbolId() + " : Symbol id đã tồn tại");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            SymbolFavourites symbolFavourites = new SymbolFavourites();
            symbolFavourites.setTransId(request.getTransId());
            symbolFavourites.setSymbolId(request.getSymbolId());
            symbolFavourites.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            symbolFavouritesRepository.save(symbolFavourites);
            return new BaseResponse<>().success(symbolFavourites);

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [addSymbolFavourites]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListSymbolFavourites(String accountTransactionId, HttpServletRequest request) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListSymbolFavourites] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getListSymbolFavourites] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(UUID.fromString(accountTransactionId), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [getListAccount] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            List<Symbol> symbolFavouritesList = symbolFavouritesRepository.getListAccountJoinSymbolFavourites(UUID.fromString(accountTransactionId));
            List<SymbolFavourite> symbolFavourites = new ArrayList<>();
            if (!symbolFavouritesList.isEmpty()) {

                Map<String, String> dataMap = getAllStringData();
                JSONObject jsonRedis = mapToJsonObject(dataMap);


                for (int i = 0; i < symbolFavouritesList.size(); i++) {
                    Symbol symbolInfo = symbolFavouritesList.get(i);
                    SymbolFavourite symbolFavourite = new SymbolFavourite();
                    symbolFavourite.setId(symbolInfo.getId());
                    symbolFavourite.setFullName(symbolInfo.getFullName());
                    symbolFavourite.setSymbol(symbolInfo.getSymbol());
                    symbolFavourite.setLogoId(symbolInfo.getLogoId());
                    symbolFavourite.setBaseCurrencyLogoId(symbolInfo.getBaseCurrencyLogoId());
                    symbolFavourite.setCurrencyLogoId(symbolInfo.getCurrencyLogoId());
                    symbolFavourite.setDescription(symbolInfo.getDescription());
                    symbolFavourite.setType(symbolInfo.getType());
                    symbolFavourite.setSubType(symbolInfo.getSubType());
                    symbolFavourite.setExchange(symbolInfo.getExchange());
                    symbolFavourite.setContractSize(symbolInfo.getContractSize());

                    GroupSymbol group = symbolRepository.getGroupBySymbol(symbolInfo.getId());
                    if (Objects.isNull(group)) {
                        continue;
                    }
                    String exchange = symbolInfo.getExchange();
                    String symbol = symbolInfo.getSymbol();

                    String keyInJsonBid = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_BID_JSON;
                    String keyInJsonChp = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_CHP_JSON;
                    String keyInJsonSpread = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_SPREAD_JSON;
                    double noneValue = 0.0;

                    if (jsonRedis.has(keyInJsonBid)) {
                        double bidValue = Double.parseDouble(jsonRedis.getString(keyInJsonBid));
                        String spreadValue = jsonRedis.getString(keyInJsonSpread);
                        double spreadRandom = Integer.parseInt(spreadValue);

                        double askValue = bidValue + spreadRandom;
                        symbolFavourite.setBid(bidValue);
                        symbolFavourite.setAsk(askValue);
                        symbolFavourite.setSpread(spreadRandom);
                    } else {
                        symbolFavourite.setBid(noneValue);
                        symbolFavourite.setAsk(noneValue);
                        symbolFavourite.setSpread(noneValue);
                    }
                    if (jsonRedis.has(keyInJsonChp)) {
                        String chpValue = jsonRedis.getString(keyInJsonChp);
                        double doubleChpValue = Double.parseDouble(chpValue);
                        symbolFavourite.setChp(doubleChpValue);
                    } else {
                        symbolFavourite.setChp(0.0);
                    }

                    symbolFavourites.add(symbolFavourite);
                }
            }
            if (!symbolFavourites.isEmpty()) {
                log.info("[INFO] [UserServiceImp] [getListSymbolFavourites] : Lấy danh sách phương thức thanh toán thành công!!");
                return new BaseResponse<>().success(symbolFavourites);
            } else {
                log.error("[ERROR] [UserServiceImp] [getListSymbolFavourites]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListSymbolFavourites]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getSymbolFavouritesById(UUID id, HttpServletRequest requestHeader) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getSymbolFavouritesById] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getSymbolFavouritesById] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            SymbolFavourites symbolFavourites = symbolFavouritesRepository.getSymbolFavouritesById(id);
            if (Objects.nonNull(symbolFavourites)) {
                log.info("[INFO] [UserServiceImp] [getSymbolFavouritesById] : Lấy danh sách phương thức thanh toán thành công!!");
                return new BaseResponse<>().success(symbolFavourites);
            } else {
                log.error("[ERROR] [UserServiceImp] [getSymbolFavouritesById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getSymbolFavouritesById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListSymbolSearchByName(String symbol) {
        try {
            List<Symbol> symbols = symbolRepository.searchBySymbolCode(symbol);
            if (!symbols.isEmpty()) {
                log.info("[INFO] [UserServiceImp] [getListSymbolSearchByName] : Lấy danh sách phương thức thanh toán thành công!!");
                return new BaseResponse<>().success(symbols);
            } else {
                log.error("[ERROR] [UserServiceImp] [getListSymbolSearchByName]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListSymbolSearchByName]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListTreeIbForClient(String requestEmail, HttpServletRequest request) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getListTreeIbForClient] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            UUID idFromEmail = repository.getIdFromEmail(requestEmail);

            String checkRelationship = "SELECT check_relationship('" + isCheckUserExits.getUserIb() + "', '" + idFromEmail + "')";
            String resultCheckRelation = String.valueOf(jdbcTemplate.queryForObject(checkRelationship, Object.class));
            if (resultCheckRelation.equals("true")) {
                String sql = "SELECT get_tree_for_user('" + idFromEmail + "')";
                String listTreeIB = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

                Gson json = new Gson();
                Object convertJSON = json.fromJson(listTreeIB, Object.class);

                if (Objects.isNull(convertJSON)) {
                    log.error("[ERROR] [UserServiceImp] [getListTreeIbForClient]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                    return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
                }
                return new BaseResponse<>().success(convertJSON);
            } else {
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getBankAccountById(UUID id, HttpServletRequest requestHeader) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getBankAccountById] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getBankAccountById] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            BankAccount bankAccount = bankAccountRepository.isCheckBankAccount(id, isCheckUserExits.getId());
            if (Objects.nonNull(bankAccount)) {
                log.info("[INFO] [UserServiceImp] [getBankAccountById] : Lấy danh sách phương thức thanh toán thành công!!");
                return new BaseResponse<>().success(bankAccount);
            } else {
                log.error("[ERROR] [UserServiceImp] [getBankAccountById]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getBankAccountById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> changeBasicInformation(HttpServletRequest requestHeaRequest, BasicInformationRequest
            request) {
        //checkToken đã hết hạn chưa?
        String token = requestHeaRequest.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [changeBasicInformation] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [changeBasicInformation] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
//            if (ValidateRequest.validatePhone(request.getPhone())) {
//                log.error("[ERROR] [UserServiceImp] [changeBasicInformation] " + request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
//                return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
//            }
            isCheckUserExits.setName(request.getFullName());
            isCheckUserExits.setPhoneNumber(request.getPhone());
            repository.save(isCheckUserExits);
            return new BaseResponse<>().success();

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [changeBasicInformation]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> authenticateCustomer(JWTAdminRequest request, HttpServletRequest httpServletRequest) {
        try {
            //checkToken đã hết hạn chưa?
            String token = httpServletRequest.getHeader("Authorization").substring(7);
            try {
                jwtTokenUtil.isTokenExpired(token);
            } catch (Exception e) {
                log.error("[ERROR] [UserServiceImp] [authenticateCustomer] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
                return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
            }

            //Check admin
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.checkLoginCustomerByAdmin(email.trim());
            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [authenticateCustomer] " + "Không Phải Admin Request");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            User users = repository.getAuthenticateCustomer(request.getEmail().trim(), request.getPassword().trim());
            final String expiredToken = String.valueOf(jwtTokenUtil.getExpirationDateFromToken(token).getTime());
            return new BaseResponse<>().success(new JwtResponse(users.getEmail(), token, expiredToken));

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [authenticateCustomer]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> searchSymbolById(HttpServletRequest requestHeader, String symbolCode, UUID
            accountTransactionId) {

        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [searchSymbolById] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [searchSymbolById] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(accountTransactionId, isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [searchSymbolById] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            List<Symbol> symbolList = symbolRepository.searchBySymbolCode(symbolCode);
            List<SymbolFavourite> symbolFavourites = new ArrayList<>();

            if (!symbolList.isEmpty()) {
                Map<String, String> dataMap = getAllStringData();
                JSONObject jsonRedis = mapToJsonObject(dataMap);

                for (int i = 0; i < symbolList.size(); i++) {
                    Symbol symbolInfo = symbolList.get(i);
                    SymbolFavourite symbolFavourite = new SymbolFavourite();
                    SymbolFavourites isSymbolFavourite = symbolFavouritesRepository.isSymbolFavourite(accountTransactionId, symbolInfo.getId());
                    if (Objects.nonNull(isSymbolFavourite)) {
                        symbolFavourite.setIsSymbolFavourite(1);
                    } else {
                        symbolFavourite.setIsSymbolFavourite(0);
                    }
                    symbolFavourite.setId(symbolInfo.getId());
                    symbolFavourite.setFullName(symbolInfo.getFullName());
                    symbolFavourite.setSymbol(symbolInfo.getSymbol());
                    symbolFavourite.setLogoId(symbolInfo.getLogoId());
                    symbolFavourite.setBaseCurrencyLogoId(symbolInfo.getBaseCurrencyLogoId());
                    symbolFavourite.setCurrencyLogoId(symbolInfo.getCurrencyLogoId());
                    symbolFavourite.setDescription(symbolInfo.getDescription());
                    symbolFavourite.setType(symbolInfo.getType());
                    symbolFavourite.setSubType(symbolInfo.getSubType());
                    symbolFavourite.setContractSize(symbolInfo.getContractSize());

                    GroupSymbol group = symbolRepository.getGroupBySymbol(symbolInfo.getId());
                    if (Objects.isNull(group)) {
                        continue;
                    }

                    String exchange = symbolInfo.getExchange();
                    String symbol = symbolInfo.getSymbol();

                    String keyInJsonBid = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_BID_JSON;
                    String keyInJsonChp = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_CHP_JSON;
                    String keyInJsonSpread = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbol + ":" + MessageUnit.FIELD_SPREAD_JSON;

                    double noneValue = 0.0;
                    if (jsonRedis.has(keyInJsonBid)) {
                        String spreadValue = jsonRedis.getString(keyInJsonSpread);
                        double spreadRandom = Integer.parseInt(spreadValue);
                        double bidValue = Double.parseDouble(jsonRedis.getString(keyInJsonBid));

                        double askValue = bidValue + spreadRandom;
                        symbolFavourite.setBid(bidValue);
                        symbolFavourite.setAsk(askValue);
                        symbolFavourite.setSpread(spreadRandom);
                    } else {
                        symbolFavourite.setBid(noneValue);
                        symbolFavourite.setAsk(noneValue);
                        symbolFavourite.setSpread(noneValue);
                    }
                    if (jsonRedis.has(keyInJsonChp)) {
                        String chpValue = jsonRedis.getString(keyInJsonChp);
                        double doubleChpValue = Double.parseDouble(chpValue);
                        symbolFavourite.setChp(doubleChpValue);
                    } else {
                        symbolFavourite.setChp(0.0);
                    }

                    symbolFavourites.add(symbolFavourite);
                }
            }
            if (!symbolFavourites.isEmpty()) {
                log.info("[INFO] [UserServiceImp] [getListSymbolFavourites] : Lấy danh sách phương thức thanh toán thành công!!");
                return new BaseResponse<>().success(symbolFavourites);
            } else {
                log.error("[ERROR] [UserServiceImp] [getListSymbolFavourites]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [searchSymbolById]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> deleteSymbolFavourite(HttpServletRequest requestHeader, SymbolFavouritesRequest request) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [deleteSymbolFavourite] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());
            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [deleteSymbolFavourite] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(request.getTransId(), isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [deleteSymbolFavourite] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            SymbolFavourites symbolFavourites = symbolFavouritesRepository.checkSymbolIsSaved(request.getTransId(), request.getSymbolId());
            if (Objects.nonNull(symbolFavourites)) {
                symbolFavouritesRepository.delete(symbolFavourites);
                return new BaseResponse<>().success();
            }
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [deleteSymbolFavourite]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> searchMasterByEmailOrTransactionAccount(HttpServletRequest requestHeader, String input, Integer page, Integer size) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [searchMasterByEmailOrTransactionAccount] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            Pageable pageable = PageRequest.of(page, size);
            PageResponse pageResponse = new PageResponse();

            Page<Object[]> resultPage = accountTransactionRepository.responseMasterResult(input, pageable);
            List<MasterResponse> masterResponses = resultPage.getContent().stream()
                    .map(result -> {
                        RequestMasterEnum requestMasterEnum = (RequestMasterEnum) result[3];
                        String requestMaster = requestMasterEnum.name();
                        return new MasterResponse(
                                (UUID) result[0],
                                (UUID) result[1],
                                (String) result[2],
                                requestMaster,
                                (String) result[4],
                                (String) result[5],
                                (String) result[6]
                        );
                    })
                    .collect(Collectors.toList());

            pageResponse.setTotal(accountTransactionRepository.countMasterResult(input));
            pageResponse.setPage(resultPage.getNumber());
            pageResponse.setSize(resultPage.getSize());
            pageResponse.setList(masterResponses);

            if (masterResponses.isEmpty()) {
                log.error("[ERROR] [UserServiceImp] [searchMasterByEmailOrTransactionAccount]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

            return new BaseResponse<>().success(pageResponse);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [searchMasterByEmailOrTransactionAccount]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getAllSymbols(HttpServletRequest requestHeader, UUID accountTransactionId) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getAllSymbols] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getAllSymbols] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            // Check co tai khoan giao dich khong?
            AccountTransaction isCheckAccountTran = accountTransactionRepository.isCheckAccountExits(accountTransactionId, isCheckUserExits.getId());
            if (Objects.isNull(isCheckAccountTran)) {
                log.error("[ERROR] [UserServiceImp] [getAllSymbols] " + " : " + MessageUnit.MESSAGE_VI_NOT_FOUND_ACCT_TRAN_ID);
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
            }

            String getDataSymbolMapGroup = "SELECT get_symbol_map_group_data()";
            String dataSymbol = String.valueOf(jdbcTemplate.queryForObject(getDataSymbolMapGroup, Object.class));

            String getJsonSymbolFavourite = "SELECT get_symbol_favourite_by_tran_id('" + accountTransactionId + "')";
            String resultSymbolFavourite = String.valueOf(jdbcTemplate.queryForObject(getJsonSymbolFavourite, Object.class));

            if (resultSymbolFavourite == MessageUnit.NULL_STRING) {
                resultSymbolFavourite = MessageUnit.JSON_NULL_ARRAY;
            }

            Map<String, String> dataMap = getAllStringData();
            JSONObject jsonRedis = mapToJsonObject(dataMap);
            JSONArray symbolFavourites = new JSONArray(resultSymbolFavourite);

            JSONArray jsonObject = new JSONArray(dataSymbol);

            for (int i = 0; i < jsonObject.length(); i++) {
                JSONObject symbol = jsonObject.getJSONObject(i);
                String exchange = symbol.getString(MessageUnit.FIELD_EXCHANGE_JSON);
                String symbolCode = symbol.getString(MessageUnit.FIELD_SYMBOL_CODE_JSON);
                String symbolId = symbol.getString(MessageUnit.FIELD_ID_JSON);

                String keyInJsonBid = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_BID_JSON;
                String keyInJsonSpread = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_SPREAD_JSON;
                String keyInJsonChp = MessageUnit.FIELD_TCMARKET + ":" + exchange + ":" + symbolCode + ":" + MessageUnit.FIELD_CHP_JSON;

                double noneValue = 0.0;
                if (jsonRedis.has(keyInJsonBid) && jsonRedis.has(keyInJsonSpread)) {
                    String bidValue = jsonRedis.getString(keyInJsonBid);
                    String spreadValue = jsonRedis.getString(keyInJsonSpread);
                    double doubleBidValue = Double.parseDouble(bidValue);
                    double spreadRandom = Double.parseDouble(spreadValue);
                    double doubleAskValue = doubleBidValue + spreadRandom;
                    symbol.put(MessageUnit.FIELD_BID_JSON, doubleBidValue);
                    symbol.put(MessageUnit.FIELD_ASK_JSON, doubleAskValue);
                    symbol.put(MessageUnit.FIELD_SPREAD_JSON, spreadRandom);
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
                for (int j = 0; j < symbolFavourites.length(); j++) {
                    JSONObject favourite = symbolFavourites.getJSONObject(j);
                    String favouriteId = favourite.getString(MessageUnit.FIELD_ID_JSON);

                    if (symbolId.equals(favouriteId)) {
                        symbol.put(MessageUnit.FIELD_SYMBOL_FAVOURITE_JSON, 1);
                        break;
                    }
                }
            }
            String jsonString = jsonObject.toString();
            Gson gson = new Gson();
            Object convertJSON = gson.fromJson(jsonString, Object.class);

            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getAllSymbols]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getAllInfoMasters(HttpServletRequest requestHeader, String accountTransactionId) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getAllInfoMasters] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());
            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [UserServiceImp] [getAllInfoMasters] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            List<ReportMonthlyResponse> monthlyProfits = getMonthlyProfits();
            List<ReportDailyResponse> dailyProfits = getDailyProfits();
            List<MoneyManagementResponse> moneyManagementResponses = getMoneyManagementProfits();

            Map<String, Map<String, Object>> mappedData = mapData(monthlyProfits, dailyProfits, moneyManagementResponses);

            Map<String, Object> transIdData = mappedData.get(accountTransactionId);
            if (transIdData != null) {
                return new BaseResponse<>().success(transIdData);
            } else {
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [getAllInfoMasters]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> notificationBankTransfer(NotificationFromBankRequest request) {
        // empty validate
        if (!ValidateRequest.isNotEmpty(request.getTranSeq())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "TranSeq: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "TranSeq: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "TranSeq : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getVaCode())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "vaCode: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "vaCode: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "vaCode : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getVaNumber())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "vaNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "vaNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "vaNumber : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getVaName())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "vaName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "vaName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "vaName : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getFromAccountName())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "fromAccountName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "fromAccountName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "fromAccountName : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getFromAccountNumber())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "fromAccountNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "fromAccountNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "fromAccountNumber : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getToAccountName())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "toAccountName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "toAccountName: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "toAccountName : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getToAccountNumber())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "toAccountNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "toAccountNumber: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "toAccountNumber : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getTranAmount())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "tranAmount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "tranAmount: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "tranAmount : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getTranRemark())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "tranRemark: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "tranRemark: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "tranRemark : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getTranDate())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "tranDate: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "tranDate: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "tranDate : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getSignature())) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer] " + "signature: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "signature: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "signature : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        try {
            return new BaseResponse<>().success();

        } catch (Exception e) {
            log.error("[ERROR] [UserServiceImp] [notificationBankTransfer]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    private Map<String, Map<String, Object>> mapData(List<ReportMonthlyResponse> monthlyProfits,
                                                     List<ReportDailyResponse> dailyProfits,
                                                     List<MoneyManagementResponse> moneyManagementResponses) {
        Map<String, List<ReportDailyResponse>> dailyProfitsMap = dailyProfits.parallelStream()
                .collect(Collectors.groupingByConcurrent(ReportDailyResponse::getTransId));

        Map<String, List<ReportMonthlyResponse>> monthlyProfitsMap = monthlyProfits.parallelStream()
                .collect(Collectors.groupingByConcurrent(ReportMonthlyResponse::getTransId));

        Map<String, MoneyManagementResponse> moneyManagementMap = moneyManagementResponses.parallelStream()
                .collect(Collectors.toConcurrentMap(MoneyManagementResponse::getTransId, response -> response));

        return moneyManagementMap.entrySet().parallelStream()
                .collect(Collectors.toConcurrentMap(
                        Map.Entry::getKey,
                        entry -> {
                            String transId = entry.getKey();
                            MoneyManagementResponse moneyManagementResponse = entry.getValue();
                            Map<String, Object> resultEntry = new HashMap<>();

                            resultEntry.put(MessageUnit.FIELD_TRANS_ID, transId);
                            resultEntry.put(MessageUnit.FIELD_TRANSACTION_ACCOUNT, moneyManagementResponse.getTransactionAccount());
                            resultEntry.put(MessageUnit.FIELD_PREFERENTIAL_FEE, moneyManagementResponse.getPreferentialFee());
                            resultEntry.put(MessageUnit.FIELD_AVERAGE_PROFIT_DAY, moneyManagementResponse.getAvgProfitDay());
                            resultEntry.put(MessageUnit.FIELD_AVERAGE_POSITIVE_PROFIT, moneyManagementResponse.getAvgPositiveProfit());
                            resultEntry.put(MessageUnit.FIELD_AVERAGE_NEGATIVE_PROFIT, moneyManagementResponse.getAvgNegativeProfit());
                            resultEntry.put(MessageUnit.FIELD_AVERAGE_BALANCE, moneyManagementResponse.getAverageBalance());
                            resultEntry.put(MessageUnit.FIELD_PERCENT, moneyManagementResponse.getPercent());

                            resultEntry.put(MessageUnit.FIELD_PROFIT_DAY, dailyProfitsMap.getOrDefault(transId, new ArrayList<>()));
                            resultEntry.put(MessageUnit.FIELD_PROFIT_MONTH, monthlyProfitsMap.getOrDefault(transId, new ArrayList<>()));
                            return resultEntry;
                        }
                ));
    }

    private List<ReportMonthlyResponse> getMonthlyProfits() {
        String sql = "SELECT * FROM get_monthly_profits();";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ReportMonthlyResponse.class));
    }

    private List<ReportDailyResponse> getDailyProfits() {
        String sql = "SELECT * FROM get_transaction_profits();";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ReportDailyResponse.class));
    }

    private List<MoneyManagementResponse> getMoneyManagementProfits() {
        String sql = "SELECT * FROM calculate_profit_metrics();";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(MoneyManagementResponse.class));
    }

    private void sendOptToMail(String mailTo, String OTP) {
        log.info("[INFO] [UserServiceImp] [sendOptToMail] : sentTo" + mailTo + ",OTP= " + OTP);
        //build context to mail
        SimpleMailMessage mailMessageOTP = MailUtil.buildContentMail(mailTo, MessageUnit.SUBJECT_OTP, MessageUnit.TEXT_OTP + OTP);
        mailSender.send(mailMessageOTP);

    }
}
