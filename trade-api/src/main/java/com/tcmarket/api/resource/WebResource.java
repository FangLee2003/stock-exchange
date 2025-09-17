package com.tcmarket.api.resource;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.entity.Group;
import com.tcmarket.api.entity.GroupSymbol;
import com.tcmarket.api.dto.response.MasterRequestResponse;
import com.tcmarket.api.entity.UserProfile;
import com.tcmarket.api.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedList;
import java.util.List;
import java.util.LinkedList;
import java.util.UUID;

@RestController
@RequestMapping("api/user")

public class WebResource {
    private final UserService service;
    private final JavaMailSender mailSender;

    public WebResource(UserService service, JavaMailSender mailSender) {
        this.service = service;
        this.mailSender = mailSender;
    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> register(@RequestBody UserRegisterRequest request) {
        return ResponseEntity.ok(service.register(request));
    }

    @RequestMapping(value = "/authenticate", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> authenticate(@RequestBody JWTRequest request) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    @RequestMapping(value = "/verify-otp", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> verifyOTP(@RequestBody VerifyOTPRequest request) {
        return ResponseEntity.ok(service.verifyOTP(request));
    }

    @RequestMapping(value = "/resend-otp", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> resendOTP(@RequestParam String email) {
        return ResponseEntity.ok(service.resendOTP(email));
    }

    @RequestMapping(value = "/verify-token", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> verifyToken(HttpServletRequest request) {
        return ResponseEntity.ok(service.verifyToken(request));
    }

    @RequestMapping(value = "/forgot-password", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> forgotPassword(@RequestParam String email) {
        return ResponseEntity.ok(service.forgotPassword(email));
    }

    @RequestMapping(value = "/change-password", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> changePassword(@RequestBody ChangePasswordRequest request, HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(service.changePassword(request, httpServletRequest));

    }

    @RequestMapping(value = "/get-user-profile", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getUserProfile(HttpServletRequest request) {
        return ResponseEntity.ok(service.getUserDetail(request));
    }

    @RequestMapping(value = "/update-user-profile", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<UserProfile>> updateUserProfile(@RequestBody UserProfileRequest request, HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(service.updateUserProfile(request, httpServletRequest));
    }


    @RequestMapping(value = "/add-bank-account", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addBankAccount(@RequestBody BankAccountRequest request, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.addBankAccount(request, requestHeader));
    }

    @RequestMapping(value = "/add-usdt-account", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addUsdtAccount(@RequestBody UsdtAccountRequest request, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.addUsdtAccount(request, requestHeader));
    }

    @RequestMapping(value = "/get-group-symbol", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getGroupSymbol() {
        return ResponseEntity.ok(service.getGroupSymbol());
    }

    @RequestMapping(value = "/upload-avatar", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> uploadAvatar(@RequestBody UploadAvatarRequest request, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.uploadAvatar(request, requestHeader));
    }

    @RequestMapping(value = "/send-contact", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> sendContact(@RequestBody SendContactRequest request) {
        return ResponseEntity.ok(service.sendContact(request));
    }

    @RequestMapping(value = "/request-master", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> requestMaster(@RequestBody AccountTransactionRequest request, HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(service.requestMaster(request, httpServletRequest));
    }

    @RequestMapping(value = "/list-account-transaction-master", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<Page<LinkedList<PageResponse>>>> masterRequestResponsePage(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(service.getMasterRequest(page, size));
    }

    @RequestMapping(value = "/list-group-map-symbol", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListGroupMapSymbol(HttpServletRequest request, @RequestParam UUID accountTransactionId) {
        return ResponseEntity.ok(service.getListGroupMapSymbol(request, accountTransactionId));
    }

    @RequestMapping(value = "/list-account-internal-transfer", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListAccountInternalTransfer(@RequestParam UUID id, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.getListAccountInternalTransfer(id, requestHeader));
    }

    @RequestMapping(value = "/list-payment-method", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListPaymentMethod() {
        return ResponseEntity.ok(service.getListPaymentMethod());
    }

    @RequestMapping(value = "/get-account-transaction-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getAccountTransactionById(@RequestParam UUID id, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.getAccountTransactionById(id, requestHeader));
    }

    @RequestMapping(value = "/add-symbol-favourites", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addSymbolFavourites(@RequestBody SymbolFavouritesRequest request, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.addSymbolFavourites(request, requestHeader));
    }

    @RequestMapping(value = "/list-symbol-favourites", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListSymbolFavourites(@RequestParam String accountTransactionId, HttpServletRequest request) {
        return ResponseEntity.ok(service.getListSymbolFavourites(accountTransactionId, request));
    }

    @RequestMapping(value = "/symbol-favourites-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getSymbolFavouritesById(@RequestParam UUID id, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.getSymbolFavouritesById(id, requestHeader));
    }

    @RequestMapping(value = "/search-name-symbol", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListSymbolSearchByName(@RequestParam String symbol) {
        return ResponseEntity.ok(service.getListSymbolSearchByName(symbol));
    }

    @RequestMapping(value = "/get-list-ib-for-client", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListTreeIbForClient(@RequestParam String requestEmail, HttpServletRequest request) {
        return ResponseEntity.ok(service.getListTreeIbForClient(requestEmail, request));
    }

    @RequestMapping(value = "/get-bank-account-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getBankAccountById(@RequestParam UUID id, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(service.getBankAccountById(id, requestHeader));
    }

    @RequestMapping(value = "/change-basic-information", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> changeBasicInformation(HttpServletRequest requestHeader, @RequestBody BasicInformationRequest request) {
        return ResponseEntity.ok(service.changeBasicInformation(requestHeader, request));
    }

    @RequestMapping(value = "/search-symbol-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> searchSymbolById(HttpServletRequest requestHeader, @RequestParam String symbolCode, @RequestParam UUID accountTransactionId) {
        return ResponseEntity.ok(service.searchSymbolById(requestHeader, symbolCode, accountTransactionId));
    }

    @RequestMapping(value = "/delete-symbol-favourite", method = RequestMethod.DELETE)
    public ResponseEntity<BaseResponse<?>> deleteSymbolFavourite(HttpServletRequest requestHeader, @RequestBody SymbolFavouritesRequest request) {
        return ResponseEntity.ok(service.deleteSymbolFavourite(requestHeader, request));
    }

    @RequestMapping(value = "/search-master-by-email-or-transaction-account", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> searchMasterByEmailOrTransactionAccount(HttpServletRequest requestHeader, @RequestParam String input, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(service.searchMasterByEmailOrTransactionAccount(requestHeader, input, page, size));
    }

    @RequestMapping(value = "/get-all-symbols", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getAllSymbols(HttpServletRequest requestHeader, @RequestParam UUID accountTransactionId) {
        return ResponseEntity.ok(service.getAllSymbols(requestHeader, accountTransactionId));
    }

    @RequestMapping(value = "/get-info-masters", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getAllInfoMasters(HttpServletRequest requestHeader, @RequestParam String accountTransactionId) {
        return ResponseEntity.ok(service.getAllInfoMasters(requestHeader, accountTransactionId));
    }

    @RequestMapping(value = "/notification-bank-transfer", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> notificationBankTransfer(@RequestBody NotificationFromBankRequest request) {
        return ResponseEntity.ok(service.notificationBankTransfer(request));
    }

}
