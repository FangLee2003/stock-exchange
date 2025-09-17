package com.tcmarket.websocket.reponsitory;

import com.tcmarket.websocket.entity.TransactionTrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.PriorityBlockingQueue;

@Repository
public interface TransactionTradeRepository extends JpaRepository<TransactionTrade, String> {

    @Transactional
    @Query(value = "select s from TransactionTrade s where s.id =:id")
    TransactionTrade getTransactionTrade(String id);

    @Transactional
    @Query(value = "select s from TransactionTrade s where DATE(s.createdDate) =:date and s.deletedDate is null ")
    List<TransactionTrade> getTransactionTradeByDate(Date date);
}
