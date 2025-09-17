package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
public class AccountTransactionDetailResponse {
    private UUID id;
    private String transactionAccount;
    private String currency;
    private Double balance;
    private String leverageCode;
    private String requestMaster;
    private String createdDate;
    private String updatedDate;
    private Double equity;
    private Double margin;
    private Double credit;
    private Double forWithdrawal;
    private String type;
    private UUID userId;
    private String name;
    private String email;
    private String linkAvatar;
    private Double freeFunds;
    private Double marginLevel;
    private Double profit;
}
