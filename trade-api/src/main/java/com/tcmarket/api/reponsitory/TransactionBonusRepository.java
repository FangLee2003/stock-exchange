package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.TransactionBonus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransactionBonusRepository extends JpaRepository<TransactionBonus, UUID> {
}
