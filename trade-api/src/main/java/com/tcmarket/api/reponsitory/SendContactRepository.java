package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.SendContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SendContactRepository extends JpaRepository<SendContact, UUID> {
}
