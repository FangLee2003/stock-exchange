package com.tcmarket.api.service;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.dto.response.MasterRequestResponse;
import com.tcmarket.api.entity.GroupSymbol;
import com.tcmarket.api.entity.PaymentMethod;
import com.tcmarket.api.entity.User;
import com.tcmarket.api.entity.UserProfile;
import org.springframework.data.domain.Page;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public interface UserService {
    BaseResponse<?> register(UserRegisterRequest request);

    BaseResponse<?> authenticate(JWTRequest request);

    BaseResponse<?> authenticateAdmin(JWTAdminRequest request);

    BaseResponse<?> verifyOTP(VerifyOTPRequest request);

    BaseResponse<?> resendOTP(String email);

    BaseResponse<?> verifyToken(HttpServletRequest request);

    BaseResponse<?> forgotPassword(String email);

    BaseResponse<?> changePassword(ChangePasswordRequest request,HttpServletRequest httpServletRequest);

    BaseResponse<UserProfile> updateUserProfile(UserProfileRequest request,HttpServletRequest httpServletRequest);

    BaseResponse<LinkedList<UserProfile>> getListCustomerDetail();

    BaseResponse<?> verifyEkyc(VerifyEkycRequest request);

    BaseResponse<?> getUserDetail(HttpServletRequest request);

    BaseResponse<?> addBankAccount(BankAccountRequest request, HttpServletRequest requestHeader);

    BaseResponse<?> addUsdtAccount(UsdtAccountRequest request, HttpServletRequest requestHeader);

    BaseResponse<?> getGroupSymbol();
    BaseResponse<?> uploadAvatar(UploadAvatarRequest request, HttpServletRequest requestHeader);


    BaseResponse<?> sendContact(SendContactRequest request);

    BaseResponse<?> requestMaster(AccountTransactionRequest request, HttpServletRequest httpServletRequest);


    BaseResponse<Page<LinkedList<PageResponse>>> getMasterRequest(Integer pageNumber, Integer pageSize);

    BaseResponse<?> getListGroupMapSymbol(HttpServletRequest request, UUID accountTransactionId);

    BaseResponse<?> getListAccountInternalTransfer(UUID id, HttpServletRequest requestHeader);
    BaseResponse<List<PaymentMethod>> getListPaymentMethod();


    BaseResponse<?> getAccountTransactionById(UUID id, HttpServletRequest requestHeader);

    BaseResponse<?> addSymbolFavourites(SymbolFavouritesRequest request, HttpServletRequest requestHeader);

    BaseResponse<?> getListSymbolFavourites(String accountTransactionId,HttpServletRequest request);

    BaseResponse<?> getSymbolFavouritesById(UUID id, HttpServletRequest requestHeader);

    BaseResponse<?> getListSymbolSearchByName(String symbol);

    BaseResponse<?> getListTreeIbForClient(String requestEmail, HttpServletRequest request);

    BaseResponse<?> getBankAccountById(UUID id, HttpServletRequest requestHeader);

    BaseResponse<?> changeBasicInformation(HttpServletRequest httpServletRequest,BasicInformationRequest request);

    BaseResponse<?> authenticateCustomer(JWTAdminRequest request, HttpServletRequest httpServletRequest);

    BaseResponse<?> searchSymbolById(HttpServletRequest requestHeader, String symbolCode, UUID accountTransactionId);

    BaseResponse<?> deleteSymbolFavourite(HttpServletRequest requestHeader, SymbolFavouritesRequest request);

    BaseResponse<?> searchMasterByEmailOrTransactionAccount(HttpServletRequest requestHeader, String input, Integer page, Integer size);

    BaseResponse<?> getAllSymbols(HttpServletRequest requestHeader,UUID accountTransactionI);

    BaseResponse<?> getAllInfoMasters(HttpServletRequest requestHeader, String accountTransactionId);

    BaseResponse<?> notificationBankTransfer(NotificationFromBankRequest request);

}
