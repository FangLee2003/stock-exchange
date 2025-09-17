package com.tcmarket.api.service;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.common.PageResponse;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.dto.response.*;
import com.tcmarket.api.entity.*;
import com.tcmarket.api.enums.TransactionHistoryEnum;
import org.springframework.data.domain.Page;

import javax.servlet.http.HttpServletRequest;
import java.sql.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public interface AdminService {
    BaseResponse<List<Leverage>> getAllListLeverage();

    BaseResponse<?> addGroup(GroupRequest request);

    BaseResponse<List<Group>> getListGroup(String type);

    BaseResponse<?> deleteGroup(GroupRequest request);

    BaseResponse<?> updateGroup(GroupRequest request);

    BaseResponse<?> revertGroup(GroupRequest request);

    BaseResponse<?> addSymbol(SymbolRequest request);

    BaseResponse<?> addGroupSymbol(GroupSymbolRequest request);

    BaseResponse<?> updateGroupSymbol(GroupSymbolRequest request);

    BaseResponse<?> deleteGroupSymbol(GroupSymbolRequest request);

    BaseResponse<?> updateSpread(GroupSymbolRequest request);

    BaseResponse<?> addBankAccountAdmin(BankAccountAdminRequest request);

    BaseResponse<?> updateBankorUsdtAccountAdmin(BankAccountAdminRequest request);

    BaseResponse<?> deleteBankAccountAdmin(BankAccountAdminRequest request);

    BaseResponse<List<BankAccountAdmin>> getListBankAccountAdmin();

    BaseResponse<?> addCurrencyAdmin(CurrencyAdminRequest request);

    BaseResponse<?> updateCurrencyAdmin(CurrencyAdminRequest request);

    BaseResponse<?> deleteCurrencyAdmin(CurrencyAdminRequest request);


    BaseResponse<?> addUSDTAccountAdmin(BankAccountAdminRequest request);


    BaseResponse<LinkedList<MasterRequestResponse>> getListRequestMaster();
    BaseResponse<List<IbRequestResponse>> getListRequestIb();


    BaseResponse<Page<LinkedList<PageResponse>>> getListUserEKYC(Integer pageNumber, Integer pageSize);

    BaseResponse<?> getSymbolWithoutGroup(HttpServletRequest request);

    BaseResponse<UserDetailResponse> getUserDetailById(UUID id);
    BaseResponse<PageResponse> getListTransactionRequest(String type,Integer page,Integer size);
    BaseResponse<?> handlerTransactionRequest(HandlerTransactionRequest request);

    BaseResponse<?> getDetailTransactionRequestById(String transactionCode);

    BaseResponse<?> getBankAccountAdminById(UUID id);

    BaseResponse<?> getAccountTransactionById(UUID id);

    BaseResponse<?> getCurrencyByAdmin(UUID id);

    BaseResponse<?> lockAccount(LockAccountRequest request);

    BaseResponse<?> getListSymbolSearchByNameAdmin(String symbol);

    BaseResponse<?> createCustomerByAdmin(UserRegisterRequest request);

    BaseResponse<PageResponse> getListCustomer(Integer page, Integer size);

    BaseResponse<?> editCustomer(CustomerRequest request);

    BaseResponse<PageResponse> getListRequestMasterPaging(Integer page, Integer size);

    BaseResponse<?> getRequestMasterByAdmin(UUID id);

    BaseResponse<PageResponse> getListAccountTransaction(Integer page, Integer size);

    BaseResponse<?> searchCustomerByEmail(String requestEmail);

    BaseResponse<?> getGroupSymbolById(UUID id);

    BaseResponse<PageResponse> getListGroupSymbol(Integer page, Integer size);

    BaseResponse<?> addAccountTransactionById(AccountTransactionRequest request);

    BaseResponse<PageResponse> getListBankAccountAdminPaging(String type, Integer page, Integer size);

    BaseResponse<?> getCurrencyById(UUID id);

    BaseResponse<?> approveMaster(ApproveMasterRequest request);

    BaseResponse<?> approveRequestIb(ApproveIbRequest request);

    BaseResponse<?> getRequestIbByAdmin(UUID id);

    BaseResponse<?> getListParentIb(UUID id, Integer page, Integer size);

    BaseResponse<?> moveCaseIb(UUID clientId, UUID parentId);

    BaseResponse<PageResponse> getListTcmarketParam(Integer page, Integer size);

    BaseResponse<?> updateTcmarketParam(TcmarketParamRequest request);

    BaseResponse<?> addTcmarketParam(TcmarketParamRequest request);

    BaseResponse<?> getListGroupAdmin();

    BaseResponse<?> getListUserEmail(String nameOrEmail);

    BaseResponse<?> changePasswordCustomer(ChangePasswordCustomerRequest request);

    BaseResponse<?> rejectEKYC(RejectEKYCRequest request);

    BaseResponse<?> getLeverageCode();

    BaseResponse<?> updateAccountTransaction(AccountTransactionRequest request);

    BaseResponse<?> getDetailByIdTcmarketParam(UUID id);

    BaseResponse<?> getValueTcmarketParam();

    BaseResponse<PageResponse> getSymbolsByIdGroup(UUID id);

    BaseResponse<PageResponse> getListCurrencyAdmin(Integer page, Integer size);

    BaseResponse<?> addSymbolsToGroup(SymbolJoinGroupRequest request);

    BaseResponse<?> deleteSymbolsToGroup(SymbolJoinGroupRequest request);


    BaseResponse<?> getGroupTransactionById(UUID id);

    BaseResponse<?> getSymbolById(UUID id);

    BaseResponse<PageResponse> getListTradePosition(String type, Integer page, Integer size);

    BaseResponse<?> updateTransactionOrder(TransactionTradeRequest request);

    BaseResponse<?> updateCloseOrder(String id);

    BaseResponse<?> getAllSymbols();

    BaseResponse<CurrencyAdminResponse> getCurrencyByCode(String code);

    BaseResponse<PageResponse> getOrderTradeById(String id);

    BaseResponse<?> getUserDetailEkycById(UUID id);

    BaseResponse<?> createTransactionBonus(TransactionBonusRequest request);

    BaseResponse<?> getAllBank();

    BaseResponse<?> getBankByCode(String code);

    BaseResponse<?> getListTreeIbForClient(HttpServletRequest request, String requestEmail);

//    BaseResponse<Page<LinkedList<PageResponse>>> getSymbolWithoutGroupPaging(Integer pageNumber, Integer pageSize);
    BaseResponse<?> createVaBankMsbVa(String expiryDate);

    BaseResponse<?> updateSpreadByIdSymbol(UpdateSpreadResponse updateSpreadResponse);
}
