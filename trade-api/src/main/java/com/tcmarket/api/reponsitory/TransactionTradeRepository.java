package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.TransactionTrade;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

public interface TransactionTradeRepository extends JpaRepository<TransactionTrade, String> {
    @Transactional
    @Query(value = "select s from TransactionTrade s where DATE(s.createdDate) =:date and s.deletedDate is null ")
    List<TransactionTrade> getTransactionTradeByDate(Date date);

    @Query(value = "select s from TransactionTrade s where (s.side = 'BUY' OR s.side = 'SELL') and s.transId=:tranId ORDER BY COALESCE(s.updatedDate, s.createdDate) DESC")
    List<TransactionTrade> getOpenPosition(UUID tranId, Pageable pageable);
    @Query(value = "select s from TransactionTrade s where (s.side = 'BUY_LIMIT' OR s.side = 'SELL_LIMIT') and s.transId=:tranId ORDER BY COALESCE(s.updatedDate, s.createdDate) DESC")
    List<TransactionTrade> getActivePosition(UUID tranId, Pageable pageable);
    @Query(value = "select s from TransactionTrade s where s.side = 'CANCEL' and s.transId=:tranId ORDER BY COALESCE(s.updatedDate, s.createdDate) DESC")
    List<TransactionTrade> getCloseTrade(UUID tranId, Pageable pageable);

    @Query(value = "select count(s) from TransactionTrade s where (s.side = 'BUY' OR s.side = 'SELL')  and s.transId=:tranId")
    int countGetOpenPosition(UUID tranId);
    @Query(value = "select count(s) from TransactionTrade s where (s.side = 'BUY_LIMIT' OR s.side = 'SELL_LIMIT') and s.transId=:tranId")
    int countGetActivePosition(UUID tranId);
    @Query(value = "select count(s) from TransactionTrade s where s.side = 'CANCEL' and s.transId=:tranId")
    int countGetCloseTrade(UUID tranId);

    @Query(value = "select s from TransactionTrade s where (s.side = 'BUY' OR s.side = 'SELL') ORDER BY COALESCE(s.updatedDate, s.createdDate) DESC")
    List<TransactionTrade> getOpenPositionAdmin(Pageable pageable);
    @Query(value = "select s from TransactionTrade s where (s.side = 'BUY_LIMIT' OR s.side = 'SELL_LIMIT') ORDER BY COALESCE(s.updatedDate, s.createdDate) DESC")
    List<TransactionTrade> getActivePositionAdmin(Pageable pageable);
    @Query(value = "select s from TransactionTrade s where s.side = 'CANCEL' ORDER BY COALESCE(s.updatedDate, s.createdDate) DESC")
    List<TransactionTrade> getCloseTradeAdmin(Pageable pageable);
    @Query(value = "select count(s) from TransactionTrade s where (s.side = 'BUY' OR s.side = 'SELL')")
    int countGetOpenPositionAdmin();
    @Query(value = "select count(s) from TransactionTrade s where (s.side = 'BUY_LIMIT' OR s.side = 'SELL_LIMIT')")
    int countGetActivePositionAdmin();
    @Query(value = "select count(s) from TransactionTrade s where s.side = 'CANCEL'")
    int countGetCloseTradeAdmin();
    @Query(value = "select s from TransactionTrade s where s.id =:id and s.deletedDate is null and s.side <> 'CANCEL'")
    TransactionTrade getTransactionTradeById(String id);
}
