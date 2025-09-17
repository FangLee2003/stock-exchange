package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod,String> {
}
