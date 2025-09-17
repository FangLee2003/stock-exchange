package com.tcmarket.api.service;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.dto.response.DepositGenQRCodeBankResponse;
import com.tcmarket.api.dto.response.UsdtAccountAminResponse;
import com.tcmarket.api.dto.response.WithdrawBankAccountResponse;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;

public interface AccountService {
    BaseResponse<?> addAccountTransaction(AccountTransactionRequest request, HttpServletRequest requestHeader);
    public BaseResponse<?> changeLeverage(AccountTransactionRequest request);

    public BaseResponse<DepositGenQRCodeBankResponse> genQRCodeDeposit(String amount);
    public BaseResponse<?> depositAccountTransaction(HttpServletRequest httpServletRequest, DepositAccountTransactionRequest request);
    //lấy tài khoản USDT của Admin
    public BaseResponse<UsdtAccountAminResponse> getUsdtAccountAdmin();

    public BaseResponse<?> transferAccountTransaction(HttpServletRequest httpServletRequest, TransferAccountTransactionRequest request);

    public BaseResponse<WithdrawBankAccountResponse> getWithdrawBankAccount(HttpServletRequest httpServletRequest, String typeBankAccount);

    public BaseResponse<?> withdrawAccountTransaction(HttpServletRequest httpServletRequest, WithdrawAccountTransactionRequest request);

    public BaseResponse<PageResponse> getListPaymentHistory(HttpServletRequest httpServletRequest, PaymentHistoryRequest request);
    public BaseResponse<?> getListLedgers(HttpServletRequest httpServletRequest, PaymentHistoryRequest request);
    public String insertTransactionHistory(UUID transId, Double amount, Double beforeAmount, Double afterAmount, Double exchangeRate, String currency, String transType, String note);
    BaseResponse<PageResponse> getAllGroup(Integer page, Integer size);

    BaseResponse<PageResponse> getListTradePosition(TransactionTradeRequest request, HttpServletRequest httpServletRequest);

    BaseResponse<?> createDepositByAdmin(DepositAccountTransactionRequest request, HttpServletRequest requestHeader);

    BaseResponse<?> createWithdrawalByAdmin(WithdrawAccountTransactionRequest request, HttpServletRequest requestHeader);
}