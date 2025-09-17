package com.tcmarket.api.resource;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.dto.response.CurrencyAdminResponse;
import com.tcmarket.api.dto.response.IbRequestResponse;
import com.tcmarket.api.dto.response.MasterRequestResponse;
import com.tcmarket.api.dto.response.UpdateSpreadResponse;
import com.tcmarket.api.entity.BankAccountAdmin;
import com.tcmarket.api.entity.UserProfile;
import com.tcmarket.api.service.AccountService;
import com.tcmarket.api.service.AdminService;
import com.tcmarket.api.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.sql.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/admin")

public class AdminResource {
    private final UserService service;
    private final AdminService adminService;
    private final AccountService accountService;

    public AdminResource(UserService service, AdminService adminService, AccountService accountService) {
        this.service = service;
        this.adminService = adminService;
        this.accountService = accountService;
    }

    @RequestMapping(value = "/authenticate", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> register(@RequestBody JWTAdminRequest request) {
        return ResponseEntity.ok(service.authenticateAdmin(request));
    }

    @RequestMapping(value = "/get-list-user-detail", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<LinkedList<UserProfile>>> getListUserDetail() {
        return ResponseEntity.ok(service.getListCustomerDetail());
    }

    @RequestMapping(value = "/verify-ekyc", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> verifyEkyc(@RequestBody VerifyEkycRequest request) {
        return ResponseEntity.ok(service.verifyEkyc(request));
    }

    @RequestMapping(value = "/add-group", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addGroup(@RequestBody GroupRequest request) {
        return ResponseEntity.ok(adminService.addGroup(request));
    }

    @RequestMapping(value = "/delete-group", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> deleteGroup(@RequestBody GroupRequest request) {
        return ResponseEntity.ok(adminService.deleteGroup(request));
    }

    @RequestMapping(value = "/update-group", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateGroup(@RequestBody GroupRequest request) {
        return ResponseEntity.ok(adminService.updateGroup(request));
    }

    @RequestMapping(value = "/revert-group", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> revertGroup(@RequestBody GroupRequest request) {
        return ResponseEntity.ok(adminService.revertGroup(request));
    }

    @RequestMapping(value = "/add-symbol", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addSymbol(@RequestBody SymbolRequest request) {
        return ResponseEntity.ok(adminService.addSymbol(request));
    }

    @RequestMapping(value = "/add-group-symbol", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addGroupSymbol(@RequestBody GroupSymbolRequest request) {
        return ResponseEntity.ok(adminService.addGroupSymbol(request));
    }

    @RequestMapping(value = "/update-group-symbol", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateGroupSymbol(@RequestBody GroupSymbolRequest request) {
        return ResponseEntity.ok(adminService.updateGroupSymbol(request));
    }

    @RequestMapping(value = "/delete-group-symbol", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> deleteGroupSymbol(@RequestBody GroupSymbolRequest request) {
        return ResponseEntity.ok(adminService.deleteGroupSymbol(request));
    }

    @RequestMapping(value = "/update-spread", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateSpread(@RequestBody GroupSymbolRequest request) {
        return ResponseEntity.ok(adminService.updateSpread(request));
    }

    @RequestMapping(value = "/add-bank-account-admin", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addBankAccountAdmin(@RequestBody BankAccountAdminRequest request) {
        return ResponseEntity.ok(adminService.addBankAccountAdmin(request));
    }

    @RequestMapping(value = "/update-bank-or-usdt-account-admin", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateBankAccountAdmin(@RequestBody BankAccountAdminRequest request) {
        return ResponseEntity.ok(adminService.updateBankorUsdtAccountAdmin(request));
    }

    @RequestMapping(value = "/delete-bank-account-admin", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> deleteBankAccountAdmin(@RequestBody BankAccountAdminRequest request) {
        return ResponseEntity.ok(adminService.deleteBankAccountAdmin(request));
    }

    @RequestMapping(value = "/get-bank-account-admin", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<List<BankAccountAdmin>>> getListBankAccountAdmin() {
        return ResponseEntity.ok(adminService.getListBankAccountAdmin());
    }

//    @RequestMapping(value = "/add-currency-admin", method = RequestMethod.POST)
//    public ResponseEntity<BaseResponse<?>> addCurrencyAdmin(@RequestBody CurrencyAdminRequest request) {
//        return ResponseEntity.ok(adminService.addCurrencyAdmin(request));
//    }

    @RequestMapping(value = "/update-currency-admin", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateCurrencyAdmin(@RequestBody CurrencyAdminRequest request) {
        return ResponseEntity.ok(adminService.updateCurrencyAdmin(request));
    }

    @RequestMapping(value = "/delete-currency-admin", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> deleteCurrencyAdmin(@RequestBody CurrencyAdminRequest request) {
        return ResponseEntity.ok(adminService.deleteCurrencyAdmin(request));
    }

    @RequestMapping(value = "/get-list-currency-admin", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListCurrencyAdmin(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListCurrencyAdmin(page, size));
    }

    @RequestMapping(value = "/add-usdt-account-admin", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addUsdtAccountAdmin(@RequestBody BankAccountAdminRequest request) {
        return ResponseEntity.ok(adminService.addUSDTAccountAdmin(request));
    }

    @RequestMapping(value = "/approve-master", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> approveMaster(@RequestBody ApproveMasterRequest request) {
        return ResponseEntity.ok(adminService.approveMaster(request));
    }

    @RequestMapping(value = "/get-list-request-master", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<LinkedList<MasterRequestResponse>>> getListRequestMaster() {
        return ResponseEntity.ok(adminService.getListRequestMaster());
    }

    @RequestMapping(value = "/get-request-ib", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<List<IbRequestResponse>>> getListRequestIb() {
        return ResponseEntity.ok(adminService.getListRequestIb());
    }

    @RequestMapping(value = "/approve-request-ib", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> approveRequestIb(@RequestBody ApproveIbRequest request) {
        return ResponseEntity.ok(adminService.approveRequestIb(request));
    }

    @RequestMapping(value = "/get-list-user-ekyc/page={pageNumber}&size={pageSize}", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<Page<LinkedList<PageResponse>>>> getListUserEKYC(@PathVariable Integer pageNumber, @PathVariable Integer pageSize) {
        return ResponseEntity.ok(adminService.getListUserEKYC(pageNumber, pageSize));
    }

    @RequestMapping(value = "/get_symbols_without_group", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getSymbolWithoutGroup(HttpServletRequest request) {
        return ResponseEntity.ok(adminService.getSymbolWithoutGroup(request));
    }

    @RequestMapping(value = "/get-user-detail-by-id/{id}", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getUserDetailById(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.getUserDetailById(id));
    }

    @RequestMapping(value = "/get-list-transaction-request", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListTransactionRequest(@RequestParam String type, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListTransactionRequest(type, page, size));
    }

    @RequestMapping(value = "/handler-transaction-request", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> handlerTransactionRequest(@RequestBody HandlerTransactionRequest request) {
        return ResponseEntity.ok(adminService.handlerTransactionRequest(request));
    }

    //    @RequestMapping(value = "/get_symbols_without_group", method = RequestMethod.GET)
//    public ResponseEntity<BaseResponse<Page<LinkedList<PageResponse>>>> getSymbolWithoutGroupPaging(@RequestParam Integer pageNumber, @RequestParam Integer pageSize){
//        return  ResponseEntity.ok(adminService.getSymbolWithoutGroupPaging(pageNumber,pageSize));
//    }
    @RequestMapping(value = "/get-detail-transaction-request-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getDetailTransactionRequestById(@RequestParam String transactionCode) {
        return ResponseEntity.ok(adminService.getDetailTransactionRequestById(transactionCode));
    }

    @RequestMapping(value = "/get-bank-account-admin-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getBankAccountAdminById(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getBankAccountAdminById(id));
    }

    @RequestMapping(value = "/get-account-transaction-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getAccountTransactionById(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getAccountTransactionById(id));
    }

    @RequestMapping(value = "/get-currency-admin-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getCurrencyByAdmin(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getCurrencyByAdmin(id));
    }

    @RequestMapping(value = "/lock-account", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> lockAccount(@RequestBody LockAccountRequest request) {
        return ResponseEntity.ok(adminService.lockAccount(request));
    }

    @RequestMapping(value = "/search-name-symbol-without-group", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListSymbolSearchByNameAdmin(@RequestParam String symbol) {
        return ResponseEntity.ok(adminService.getListSymbolSearchByNameAdmin(symbol));
    }

    @RequestMapping(value = "/create-customer", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> createCustomerByAdmin(@RequestBody UserRegisterRequest request) {
        return ResponseEntity.ok(adminService.createCustomerByAdmin(request));
    }

    @RequestMapping(value = "/get-list-customer", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListCustomer(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListCustomer(page, size));
    }

    @RequestMapping(value = "/edit-customer", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> editCustomer(@RequestBody CustomerRequest request) {
        return ResponseEntity.ok(adminService.editCustomer(request));
    }

    @RequestMapping(value = "/get-list-account-transaction", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListAccountTransaction(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListAccountTransaction(page, size));
    }

    @RequestMapping(value = "/get-request-master-paging", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListRequestMasterPaging(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListRequestMasterPaging(page, size));
    }

    @RequestMapping(value = "/get-request-master-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getRequestMasterByAdmin(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getRequestMasterByAdmin(id));
    }

    @RequestMapping(value = "/search-customer-by-email", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> searchCustomerByEmail(@RequestParam String requestEmail) {
        return ResponseEntity.ok(adminService.searchCustomerByEmail(requestEmail));
    }

    @RequestMapping(value = "/get-group-symbol-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getGroupSymbolById(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getGroupSymbolById(id));
    }

    @RequestMapping(value = "/get-list-group-symbol", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListGroupSymbol(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListGroupSymbol(page, size));
    }

    @RequestMapping(value = "/add-account-transaction-by-id", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addAccountTransactionById(@RequestBody AccountTransactionRequest request) {
        return ResponseEntity.ok(adminService.addAccountTransactionById(request));
    }

    @RequestMapping(value = "/get-list-bank-account-admin", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListBankAccountAdminPaging(@RequestParam String type, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListBankAccountAdminPaging(type, page, size));
    }

    @RequestMapping(value = "/get-currency-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getCurrencyById(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getCurrencyById(id));
    }

    @RequestMapping(value = "/get-request-ib-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getRequestIbByAdmin(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getRequestIbByAdmin(id));
    }

    @RequestMapping(value = "/get-list-ib-parent", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListParentIb(@RequestParam UUID id, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListParentIb(id, page, size));
    }

    @RequestMapping(value = "/move-case-ib", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> moveCaseIb(@RequestParam UUID clientId, @RequestParam UUID parentId) {
        return ResponseEntity.ok(adminService.moveCaseIb(clientId, parentId));
    }

    @RequestMapping(value = "/get-list-tcmarket-param", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListTcmarketParam(@RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListTcmarketParam(page, size));
    }

    @RequestMapping(value = "/update-tcmarket-param", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateTcmarketParam(@RequestBody TcmarketParamRequest request) {
        return ResponseEntity.ok(adminService.updateTcmarketParam(request));
    }

    @RequestMapping(value = "/add-tcmarket-param", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addTcmarketParam(@RequestBody TcmarketParamRequest request) {
        return ResponseEntity.ok(adminService.addTcmarketParam(request));
    }

    @RequestMapping(value = "/get-list-transaction-group", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListGroupAdmin() {
        return ResponseEntity.ok(adminService.getListGroupAdmin());
    }

    @RequestMapping(value = "/get-list-user-email", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListUserEmail(@RequestParam String nameOrEmail) {
        return ResponseEntity.ok(adminService.getListUserEmail(nameOrEmail));
    }

    @RequestMapping(value = "/change-password-customer", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> changePasswordCustomer(@RequestBody ChangePasswordCustomerRequest request) {
        return ResponseEntity.ok(adminService.changePasswordCustomer(request));
    }

    @RequestMapping(value = "/reject-ekyc", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> verifyEkyc(@RequestBody RejectEKYCRequest request) {
        return ResponseEntity.ok(adminService.rejectEKYC(request));
    }

    @RequestMapping(value = "/get-leverage-code", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getLeverageCode() {
        return ResponseEntity.ok(adminService.getLeverageCode());
    }

    @RequestMapping(value = "/update-account-transaction", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateAccountTransaction(@RequestBody AccountTransactionRequest request) {
        return ResponseEntity.ok(adminService.updateAccountTransaction(request));
    }

    @RequestMapping(value = "/get-detail-by-id-tcmarket-param", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getDetailByIdTcmarketParam(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getDetailByIdTcmarketParam(id));
    }

    @RequestMapping(value = "/get-value-tcmarket-param", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getValueTcmarketParam() {
        return ResponseEntity.ok(adminService.getValueTcmarketParam());
    }

    @RequestMapping(value = "/get-symbols-by-id-group", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getSymbolsByIdGroup(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getSymbolsByIdGroup(id));
    }

    @RequestMapping(value = "/add-symbols-to-group", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addSymbolsToGroup(@RequestBody SymbolJoinGroupRequest request) {
        return ResponseEntity.ok(adminService.addSymbolsToGroup(request));
    }

    @RequestMapping(value = "/delete-symbols-to-group", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> deleteSymbolsToGroup(@RequestBody SymbolJoinGroupRequest request) {
        return ResponseEntity.ok(adminService.deleteSymbolsToGroup(request));
    }

    @RequestMapping(value = "/get-transaction-group-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getGroupTransactionById(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getGroupTransactionById(id));
    }

    @RequestMapping(value = "/get-symbol-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getSymbolById(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getSymbolById(id));
    }

    @RequestMapping(value = "/get-list-trade-position", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getListTradePosition(@RequestParam String type, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseEntity.ok(adminService.getListTradePosition(type, page, size));
    }

    @RequestMapping(value = "/update-transaction-order", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateTransactionOrder(@RequestBody TransactionTradeRequest request) {
        return ResponseEntity.ok(adminService.updateTransactionOrder(request));
    }

    @RequestMapping(value = "/update-close-order", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateCloseOrder(@RequestParam String id) {
        return ResponseEntity.ok(adminService.updateCloseOrder(id));
    }

    @RequestMapping(value = "/authenticate-customer-by-admin", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> loginCustomer(@RequestBody JWTAdminRequest request, HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(service.authenticateCustomer(request, httpServletRequest));
    }

    @RequestMapping(value = "/get-all-symbols", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getAllSymbols() {
        return ResponseEntity.ok(adminService.getAllSymbols());
    }

    @RequestMapping(value = "/get-currency", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<CurrencyAdminResponse>> getCurrencyByCode(@RequestParam String code) {
        return ResponseEntity.ok(adminService.getCurrencyByCode(code));
    }

    @RequestMapping(value = "/get-order-trade-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<PageResponse>> getOrderTradeById(@RequestParam String id) {
        return ResponseEntity.ok(adminService.getOrderTradeById(id));
    }

    @RequestMapping(value = "/get-user-detail-ekyc-by-id", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getUserDetailEkycById(@RequestParam UUID id) {
        return ResponseEntity.ok(adminService.getUserDetailEkycById(id));
    }

    @RequestMapping(value = "/create-deposit-by-admin", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> createDepositByAdmin(@RequestBody DepositAccountTransactionRequest request, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(accountService.createDepositByAdmin(request, requestHeader));
    }

    @RequestMapping(value = "/create-withdrawal-by-admin", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> createWithdrawalByAdmin(@RequestBody WithdrawAccountTransactionRequest request, HttpServletRequest requestHeader) {
        return ResponseEntity.ok(accountService.createWithdrawalByAdmin(request, requestHeader));
    }

    @RequestMapping(value = "/create-transaction-bonus", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> createTransactionBonus(@RequestBody TransactionBonusRequest request) {
        return ResponseEntity.ok(adminService.createTransactionBonus(request));
    }

    @RequestMapping(value = "/get-all-bank", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getAllBank() {
        return ResponseEntity.ok(adminService.getAllBank());
    }

    @RequestMapping(value = "/get-bank-by-code", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getBankByCode(@RequestParam String code) {
        return ResponseEntity.ok(adminService.getBankByCode(code));
    }

    @RequestMapping(value = "/get-list-ib-for-client", method = RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListTreeIbForClient(HttpServletRequest request, @RequestParam String requestEmail) {
        return ResponseEntity.ok(adminService.getListTreeIbForClient(request, requestEmail));
    }

    @RequestMapping(value = "/create-va-bank-msb-va", method = RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> createVaBankMsbVa(@RequestParam String expiryDate) {
        return ResponseEntity.ok(adminService.createVaBankMsbVa(expiryDate));
    }

    @RequestMapping(value = "/update-spread-by-id-symbol", method = RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> updateSpreadByIdSymbol(@RequestBody UpdateSpreadResponse updateSpreadResponse) {
        return ResponseEntity.ok(adminService.updateSpreadByIdSymbol(updateSpreadResponse));
    }
}
