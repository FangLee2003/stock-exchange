package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class MoneyManagementResponse {
    private String transId;
    private String transactionAccount;
    private Integer preferentialFee;
    private Double avgProfitDay;
    private Double avgPositiveProfit;
    private Double avgNegativeProfit;
    private Double averageBalance;
    private Double percent;
}
