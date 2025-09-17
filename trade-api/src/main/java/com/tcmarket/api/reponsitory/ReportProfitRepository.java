package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.ReportProfit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ReportProfitRepository extends JpaRepository<ReportProfit, UUID> {
    @Query(value = "SELECT rp.created_date, rp.profit_day " +
            "FROM report_profit rp " +
            "JOIN account_transaction a ON rp.trans_id = a.id " +
            "WHERE rp.trans_id = :transId AND rp.created_date BETWEEN (CURRENT_DATE - MAKE_INTERVAL(days => :numberOfDays)) AND CURRENT_DATE",
            nativeQuery = true)
    List<Object[]> findDateAndProfitByTransId(UUID transId, int numberOfDays);
}
