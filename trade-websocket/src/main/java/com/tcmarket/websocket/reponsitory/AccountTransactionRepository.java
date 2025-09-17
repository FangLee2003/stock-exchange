package com.tcmarket.websocket.reponsitory;

import com.tcmarket.websocket.entity.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, UUID> {
    @Query(value = "select id from AccountTransaction")
    List<String> getListAccountTransaction();
}
