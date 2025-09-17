package com.tcmarket.api.reponsitory;

import com.tcmarket.api.entity.UserOTP;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface UserOTPRepository extends JpaRepository<UserOTP, UUID> {
    @Query(value = "select o from UserOTP o where o.email =:email and o.otp =:otp")
    UserOTP getUserOTPExpiredDate(String email,String otp);

    @Query(value = "select o from UserOTP o where o.email =:email")
    List<UserOTP> getListOTPNoExpiredDate(String email);
}
