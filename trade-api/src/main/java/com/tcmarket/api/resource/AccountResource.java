package com.tcmarket.api.resource;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.dto.response.DepositGenQRCodeBankResponse;
import com.tcmarket.api.dto.response.UsdtAccountAminResponse;
import com.tcmarket.api.dto.response.WithdrawBankAccountResponse;
import com.tcmarket.api.entity.Leverage;
import com.tcmarket.api.service.AccountService;
import com.tcmarket.api.service.AdminService;
import com.tcmarket.api.service.impl.UserServiceImp;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("api/acct")
//@CrossOrigin
public class AccountResource {
    private final AdminService adminService;
    private final AccountService accountService;


    public AccountResource(AdminService adminService, AccountService accountService) {
        this.adminService = adminService;
        this.accountService = accountService;
    }

    @RequestMapping(value="/get-list-leverage",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<List<Leverage>>> getListLeverage(){
        return  ResponseEntity.ok(adminService.getAllListLeverage());
    }

    @RequestMapping(value="/get-list-group",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListGroup(@RequestParam(defaultValue = "ALL")  String type){
        return  ResponseEntity.ok(adminService.getListGroup(type));
    }

    @RequestMapping(value="/add-account-transaction",method =  RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addAccountTransaction(@RequestBody AccountTransactionRequest request, HttpServletRequest requestHeader){
        return ResponseEntity.ok(accountService.addAccountTransaction(request, requestHeader));
    }

    @RequestMapping(value="/change-leverage",method =  RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> changeLeverage(@RequestBody AccountTransactionRequest request){
        return ResponseEntity.ok(accountService.changeLeverage(request));
    }
    @RequestMapping(value="/get-qr-code-deposit",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<DepositGenQRCodeBankResponse>> genQRCodeDeposit(@RequestParam String amount){

        return ResponseEntity.ok(accountService.genQRCodeDeposit(amount));
    }
    @RequestMapping(value="/deposit-account-transaction",method =  RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> depositAccountTransaction(@RequestBody DepositAccountTransactionRequest request, HttpServletRequest requestHeader){
        return ResponseEntity.ok(accountService.depositAccountTransaction(requestHeader, request));
    }
    @RequestMapping(value="/get-usdt-account-admin",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<UsdtAccountAminResponse>> getUsdtAccountAdmin(){
        return ResponseEntity.ok(accountService.getUsdtAccountAdmin());
    }
    @RequestMapping(value="/transfer-account-transaction",method =  RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> transferAccountTransaction(@RequestBody TransferAccountTransactionRequest request, HttpServletRequest requestHeader){
        return ResponseEntity.ok(accountService.transferAccountTransaction(requestHeader, request));
    }
    @RequestMapping(value="/get-withdraw-bank-account",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<WithdrawBankAccountResponse>> getWithdrawBankAccount(HttpServletRequest httpServletRequest, @RequestParam String typeBankAccount){
        return ResponseEntity.ok(accountService.getWithdrawBankAccount(httpServletRequest,typeBankAccount));
    }
    @RequestMapping(value="/withdraw-account-transaction",method =  RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> withdrawAccountTransaction(@RequestBody WithdrawAccountTransactionRequest request, HttpServletRequest requestHeader){
        return ResponseEntity.ok(accountService.withdrawAccountTransaction(requestHeader, request));
    }
    @RequestMapping(value="/get-list-payment-history",method =  RequestMethod.POST)
    public ResponseEntity<BaseResponse<PageResponse>> getListPaymentHistory(@RequestBody PaymentHistoryRequest request, HttpServletRequest requestHeader){
        return ResponseEntity.ok(accountService.getListPaymentHistory(requestHeader, request));
    }
    @RequestMapping(value="/get-list-ledgers",method =  RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> getListLedgers(@RequestBody PaymentHistoryRequest request, HttpServletRequest requestHeader){
        return ResponseEntity.ok(accountService.getListLedgers(requestHeader, request));
    }
    @RequestMapping(value = "/get-all-group", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getAllGroup(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(accountService.getAllGroup(page, size));
    }
    @RequestMapping(value = "/get-list-trade-position", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<PageResponse>> getListTradePosition(@RequestBody TransactionTradeRequest request, HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(accountService.getListTradePosition(request, httpServletRequest));
    }
}
