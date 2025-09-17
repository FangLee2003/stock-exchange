package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.AccountTransaction;
import com.tcmarket.api.entity.TransactionRequest;
import com.tcmarket.api.enums.TransactionHistoryEnum;
import com.tcmarket.api.enums.TransactionRequestEnum;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TransactionRequestRepository extends JpaRepository<TransactionRequest,String> {
    @Query(value = "select tr from TransactionRequest tr  where tr.transactionType =:transactionType and tr.status =:status ORDER BY COALESCE(tr.updatedDate, tr.createdDate) DESC")
    List<TransactionRequest> getListTransactionRequest(TransactionHistoryEnum transactionType, TransactionRequestEnum status, Pageable pageable);
    @Query(value = "select tr from TransactionRequest tr  where  tr.status =:status ORDER BY COALESCE(tr.updatedDate, tr.createdDate) DESC")
    List<TransactionRequest> getListTransactionRequestByStatus( TransactionRequestEnum status,Pageable pageable);

    @Query(value = "select count(tr) from TransactionRequest tr  where tr.transactionType =:transactionType and tr.status =:status")
    int getCountListTransactionRequest(TransactionHistoryEnum transactionType, TransactionRequestEnum status);
    @Query(value = "select count(tr) from TransactionRequest tr  where  tr.status =:status")
    int getCountListTransactionRequestByStatus( TransactionRequestEnum status);

    @Query(value = "select tr from TransactionRequest tr where tr.transId = :id order by tr.createdDate desc")
    List<TransactionRequest> getLastPayment( UUID id,Pageable pageable);

    @Query(value = "SELECT t FROM TransactionRequest t WHERE t.transactionCode =:transactionCode")
    TransactionRequest getDetailTransactionRequestById(String transactionCode);
    @Query(value = "select count(tr) from TransactionRequest tr  where  tr.transId = :id")
    int getTotalLastPayment(UUID id);

    @Query(value = "select tr from TransactionRequest tr where tr.transId = :id and tr.status ='APPROVE' ORDER BY COALESCE(tr.updatedDate, tr.createdDate) DESC")
    List<TransactionRequest> getListLedgers( UUID id,Pageable pageable);
    @Query(value = "select count(tr) from TransactionRequest tr  where  tr.transId = :id and tr.status ='APPROVE'")
    int getTotalListLedgers(UUID id);
}
