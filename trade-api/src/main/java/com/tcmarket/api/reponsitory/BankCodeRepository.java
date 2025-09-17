package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.BankCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BankCodeRepository extends JpaRepository<BankCode, Integer> {
    @Query(value = "select b from BankCode b where b.code =:code")
    BankCode getBankByCode(String code);
}
