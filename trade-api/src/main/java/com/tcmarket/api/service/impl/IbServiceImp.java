package com.tcmarket.api.service.impl;

import com.google.gson.Gson;
import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.constants.MessageUnit;
import com.tcmarket.api.dto.request.IbLinkRequest;
import com.tcmarket.api.dto.request.IbRegisterRequest;
import com.tcmarket.api.dto.response.IbLinkResponse;
import com.tcmarket.api.entity.*;
import com.tcmarket.api.enums.AccountLockEnum;
import com.tcmarket.api.enums.IbRequestEnum;
import com.tcmarket.api.reponsitory.IbLinkRepository;
import com.tcmarket.api.reponsitory.IbRegisterRepository;
import com.tcmarket.api.reponsitory.UserOTPRepository;
import com.tcmarket.api.reponsitory.UserRepository;
import com.tcmarket.api.service.IbService;
import com.tcmarket.api.utils.MailUtil;
import com.tcmarket.api.utils.ValidateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.tcmarket.api.utils.JwtTokenUtil;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class IbServiceImp implements IbService {
    private static final Logger log = LoggerFactory.getLogger(UserServiceImp.class);
    private final UserRepository repository;
    private final JwtTokenUtil jwtTokenUtil;
    private final IbRegisterRepository ibRegisterRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final JdbcTemplate jdbcTemplate;

    private final UserOTPRepository userOTPRepository;
    private final IbLinkRepository ibLinkRepository;

    public IbServiceImp(UserRepository repository, JwtTokenUtil jwtTokenUtil, IbRegisterRepository ibRegisterRepository, UserRepository userRepository, JavaMailSender mailSender, JdbcTemplate jdbcTemplate, UserOTPRepository userOTPRepository, IbLinkRepository ibLinkRepository) {
        this.repository = repository;
        this.jwtTokenUtil = jwtTokenUtil;
        this.ibRegisterRepository = ibRegisterRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
        this.jdbcTemplate = jdbcTemplate;
        this.userOTPRepository = userOTPRepository;
        this.ibLinkRepository = ibLinkRepository;
    }

    @Override
    public BaseResponse<?> requestIb(HttpServletRequest requestHeader) {
        //checkToken đã hết hạn chưa?
        String token = requestHeader.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [requestIb] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [IbServiceImp] [requestIb] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            if (IbRequestEnum.REQUEST.getType().equalsIgnoreCase(String.valueOf(isCheckUserExits.getRequestIb()))) {
                log.error("[ERROR] [AdminServiceImp] [requestIb] " + "RequestIb: " + MessageUnit.MESSAGE_VI_INVALID_REQUEST_IB);
                return new BaseResponse<>().error(MessageUnit.INVALID_REQUEST_IB, "RequestIb: " + MessageUnit.MESSAGE_VI_INVALID_REQUEST_IB, "RequestIb : " + MessageUnit.MESSAGE_EN_INVALID_REQUEST_IB, null);
            }

            isCheckUserExits.setRequestIb(IbRequestEnum.REQUEST);
            isCheckUserExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));

            repository.saveAndFlush(isCheckUserExits);
            return new BaseResponse<>().success(isCheckUserExits);

        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [requestIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<LinkedList<UserProfile>> getLinkIb(HttpServletRequest request) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getLinkIb] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [IbServiceImp] [getLinkIb] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }
            //Check da tro thanh IB chua
            if(!IbRequestEnum.SUCCESS.equals(isCheckUserExits.getRequestIb())){
                log.error("[ERROR] [IbServiceImp] [getLinkIb] " + email + " : " + " chưa đăng kí trở thành IB !!!");
                return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, email + " : " + MessageUnit.INTERNAL_ERROR_SERVER, email + " : " + MessageUnit.INTERNAL_ERROR_SERVER, null);
            }
            UUID uuid = UUID.randomUUID();
            IbLinkResponse ibRequestResponse = new IbLinkResponse();
            ibRequestResponse.setIdParent(isCheckUserExits.getId());
            ibRequestResponse.setIdClient(uuid);

            IbLink ibLink = new IbLink();
            ibLink.setUserId(isCheckUserExits.getId());
            ibLink.setUserGenId(uuid);
            ibLink.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
            LocalDateTime localDateTime = currentTimestamp.toLocalDateTime();
            LocalDateTime newLocalDateTime = localDateTime.plusDays(1);
            Timestamp newTimestamp = Timestamp.valueOf(newLocalDateTime);
            ibLink.setExpriedDate(newTimestamp);
            ibLinkRepository.save(ibLink);

            return new BaseResponse<>().success(ibRequestResponse);

        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getLinkIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<LinkedList<UserProfile>> getLinkClient(HttpServletRequest request) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getLinkClient] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [IbServiceImp] [getLinkClient] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            UUID uuid = UUID.randomUUID();
            IbLinkResponse ibRequestResponse = new IbLinkResponse();
            ibRequestResponse.setIdParent(isCheckUserExits.getId());
            ibRequestResponse.setIdClient(uuid);

            IbLink ibLink = new IbLink();
            ibLink.setUserId(isCheckUserExits.getId());
            ibLink.setUserGenId(uuid);
            ibLink.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
            LocalDateTime localDateTime = currentTimestamp.toLocalDateTime();
            LocalDateTime newLocalDateTime = localDateTime.plusDays(1);
            Timestamp newTimestamp = Timestamp.valueOf(newLocalDateTime);
            ibLink.setExpriedDate(newTimestamp);
            ibLinkRepository.save(ibLink);

            return new BaseResponse<>().success(ibRequestResponse);

        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getLinkClient]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<LinkedList<IB>> getCaseIb(HttpServletRequest request) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getCaseIb] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }
        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [IbServiceImp] [getCaseIb] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            UUID uuid = UUID.randomUUID();
            IbLinkResponse ibRequestResponse = new IbLinkResponse();
            ibRequestResponse.setIdParent(isCheckUserExits.getId());
            ibRequestResponse.setIdClient(uuid);
            return new BaseResponse<>().success(ibRequestResponse);

        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getCaseIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> getListTreeIb(HttpServletRequest request) {
        //checkToken đã hết hạn chưa?
        String token = request.getHeader("Authorization").substring(7);
        try {
            jwtTokenUtil.isTokenExpired(token);
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [getListTreeIb] " + MessageUnit.MESSAGE_VI_TOKEN_EXPIRED);
            return new BaseResponse<>().error(MessageUnit.TOKEN_EXPIRED, MessageUnit.MESSAGE_VI_TOKEN_EXPIRED, MessageUnit.MESSAGE_EN_TOKEN_EXPIRED, null);
        }

        try {
            // Check user ton tai trong db khong
            String email = jwtTokenUtil.decodeToken(token);
            User isCheckUserExits = repository.findByEmail(email.trim());

            if (Objects.isNull(isCheckUserExits)) {
                log.error("[ERROR] [IbServiceImp] [getCaseIb] " + email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                return new BaseResponse<>().error(MessageUnit.USER_EXITS, email + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, email + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
            }

            String sql = "SELECT get_tree_for_user('" + isCheckUserExits.getUserIb() + "')";
            String listTreeIB = String.valueOf(jdbcTemplate.queryForObject(sql, Object.class));

            Gson json = new Gson();
            Object convertJSON = json.fromJson(listTreeIB, Object.class);

            if (Objects.isNull(convertJSON)) {
                log.error("[ERROR] [IbServiceImp] [getCaseIb]: " + MessageUnit.MESSAGE_VI_NO_DATA);
                return new BaseResponse<>().error(MessageUnit.NO_DATA, MessageUnit.MESSAGE_VI_NO_DATA, MessageUnit.MESSAGE_EN_NO_DATA, null);
            }

            return new BaseResponse<>().success(convertJSON);
        } catch (Exception e) {
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<?> addRegisterIb(IbRegisterRequest request) {
        // empty validate Ib table
        if (!ValidateRequest.isNotEmpty(request.getUserIb())) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + "UserId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "UserId: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "UserId : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getIdParent())) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + "IdParent: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "IdParent: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "IdParent : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(String.valueOf(request.getPrice()))) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + "Price: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Giá: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Price : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }

        //validate request user table
        if (!ValidateRequest.validateEmail(request.getEmail())) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
        }
//        if (ValidateRequest.validatePhone(request.getPhone())) {
//            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG);
//            return new BaseResponse<>().error(MessageUnit.FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_VI_FORMAT_WRONG, request.getPhone() + " : " + MessageUnit.MESSAGE_EN_FORMAT_WRONG, null);
//        }
        if (!ValidateRequest.isNotEmpty(request.getUserName())) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + "Username: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Tên đăng nhập : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Username : " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);
        }
        if (!ValidateRequest.isNotEmpty(request.getPassword())) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + "Password: " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS);
            return new BaseResponse<>().error(MessageUnit.REQUIRED_FIELDS, "Mật khẩu : " + MessageUnit.MESSAGE_VI_REQUIRED_FIELDS, "Password: " + MessageUnit.MESSAGE_EN_REQUIRED_FIELDS, null);

        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS);
            return new BaseResponse<>().error(MessageUnit.NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_VI_NO_MATCHING_FIELDS, request.getPassword() + "," + request.getConfirmPassword() + " : " + MessageUnit.MESSAGE_EN_NO_MATCHING_FIELDS, null);
        }


        IbLink ibLink = ibLinkRepository.checkIblink(UUID.fromString(request.getIdParent()), UUID.fromString(request.getUserIb()));
        if (Objects.isNull(ibLink)) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + " : Mã giới thiệu  không tồn tại hoặc hết hạn");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }


        //Check parent id có tồn tại trong bảng user không?
        Optional<User> isCheckParentId = repository.findById(UUID.fromString(request.getIdParent()));
        if (!isCheckParentId.isPresent()) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + request.getIdParent() + " : ID parent không tồn tại");
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }


        // Kiểm tra đã có tài khoản nào sử dụng link này chưa
        User userIbExists = userRepository.findUserIb(UUID.fromString(request.getUserIb()));
        if (Objects.nonNull(userIbExists)) {
            // xóa mềm bảng ghi trong bảng ib_link
            ibLink.setDeletedDate(new Timestamp(System.currentTimeMillis()));
            ibLinkRepository.save(ibLink);
            log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + MessageUnit.MESSAGE_VI_IB_LINK_EXITS);
            return new BaseResponse<>().error(MessageUnit.IB_LINK_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_IB_LINK_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_IB_LINK_EXITS, null);
        }

        try {
            // Check xem email user đã tồn tại chưa?
            User isCheckUserExits = repository.findByEmail(request.getEmail().trim());
            if (Objects.nonNull(isCheckUserExits)) {
                if (Objects.nonNull(isCheckUserExits.getVerifyOTP())) {
                    log.error("[ERROR] [IbServiceImp] [addRegisterIb] " + request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS);
                    return new BaseResponse<>().error(MessageUnit.USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_VI_USER_EXITS, request.getEmail() + " : " + MessageUnit.MESSAGE_EN_USER_EXITS, null);
                }
                isCheckUserExits.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                userRepository.save(isCheckUserExits);
            } else {
                isCheckUserExits = new User();
                isCheckUserExits.setUserIb(UUID.fromString(request.getUserIb()));
                isCheckUserExits.setEmail(request.getEmail());
                isCheckUserExits.setName(request.getUserName());
                isCheckUserExits.setPhoneNumber(request.getPhone());
                isCheckUserExits.setPassword(request.getPassword());
                isCheckUserExits.setIsAdmin(0);
                isCheckUserExits.setStatus(AccountLockEnum.OPEN);
                if (MessageUnit.TYPE_SUCCESS_REQUEST_IB.equals(request.getType().toUpperCase())) {
                    isCheckUserExits.setRequestIb(IbRequestEnum.SUCCESS);
                } else if (MessageUnit.TYPE_INIT_REQUEST_IB.equals(request.getType().toUpperCase())) {
                    isCheckUserExits.setRequestIb(IbRequestEnum.INIT);
                } else {
                    log.error("[ERROR] [IbServiceImp] [addRegisterIb]: " + "Type is init success");
                    return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
                }
                isCheckUserExits.setCreatedDate(new Timestamp(System.currentTimeMillis()));
                userRepository.save(isCheckUserExits);
            }
            //insert ib table
            IB IB = new IB();
            IB.setUserId(UUID.fromString(request.getUserIb()));
            IB ib = repository.getUserIbFromIdParent(UUID.fromString(request.getIdParent()));
            IB.setIdParent(isCheckParentId.get().getUserIb());
            IB.setLevel(ib.getLevel() + 1);
            IB.setPrice(request.getPrice());
            ibRegisterRepository.save(IB);

            //Save OTP
            String otp = MailUtil.generateOTP();
            UserOTP newOTP = new UserOTP();
            newOTP.setEmail(request.getEmail().trim());
            newOTP.setOtp(otp);
            newOTP.setExpiredDate(new Timestamp(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)));
            userOTPRepository.saveAndFlush(newOTP);
            //send OTP to device for verify OTP
            sendOptToMail(request.getEmail(), otp);
            return new BaseResponse<>().success(isCheckUserExits);
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [addRegisterIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    @Override
    public BaseResponse<?> verifyIb(String userId, String userGenId) {
        try {
            IbLink ibLink = ibLinkRepository.checkIblink(UUID.fromString(userId), UUID.fromString(userGenId));
            if (Objects.nonNull(ibLink)) {
                Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
                if (currentTimestamp.getTime() <= ibLink.getExpriedDate().getTime()) {
                    return new BaseResponse<>().success(ibLink);
                } else {
                    log.error("[ERROR] [IbServiceImp] [verifyIb] " + ibLink.getExpriedDate() + " : liên kết đã hết hạn");
                    return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
                }
            } else {
                log.error("[ERROR] [IbServiceImp] [verifyIb] " + userId + " : liên kết không đúng");
                return new BaseResponse<>().error(MessageUnit.INVALID_LINK_IB, MessageUnit.MESSAGE_VI_INVALID_LINK_IB, MessageUnit.MESSAGE_EN_INVALID_LINK_IB, null);
            }
        } catch (Exception e) {
            log.error("[ERROR] [IbServiceImp] [verifyIb]: " + e.getMessage());
            return new BaseResponse<>().error(MessageUnit.INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_VI_INTERNAL_ERROR_SERVER, MessageUnit.MESSAGE_EN_INTERNAL_ERROR_SERVER, null);
        }
    }

    private void sendOptToMail(String mailTo, String OTP) {
        log.info("[INFO] [IbServiceImp] [sendOptToMail] : sentTo " + mailTo + " ,OTP= " + OTP);
        //build context to mail
        SimpleMailMessage mailMessageOTP = MailUtil.buildContentMail(mailTo, MessageUnit.SUBJECT_OTP, MessageUnit.TEXT_OTP + OTP);
        mailSender.send(mailMessageOTP);

    }
}