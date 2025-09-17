package com.tcmarket.api.dto.response;

import com.tcmarket.api.entity.AccountTransaction;
import com.tcmarket.api.entity.BankAccount;
import com.tcmarket.api.entity.UserProfile;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.UUID;
@Getter
@Setter
public class GetListEkycResponse {
    private UUID id;
    private UUID userIb;
    private String email;
    private String name;
    private String phoneNumber;
    private String verifyOTP;
    private String requestIb;
    private Integer isAdmin;
    private String linkAvatar;
    private String status;
    private String createdDate;
    private String updatedDate;

    private Set<UserDetailResponse.UserProfile> userProfiles;
    private List<UserDetailResponse.BankAccount> bankAccounts;
    private List<UserDetailResponse.TransactionAccount> transactionAccounts;
}
