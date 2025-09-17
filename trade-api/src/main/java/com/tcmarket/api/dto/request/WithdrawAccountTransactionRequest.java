package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class WithdrawAccountTransactionRequest {
    private String transactionCode;
    private UUID transId;
    private UUID bankAccountId;
    private Double amount;
    private Double exchangeRate;
    private String currency;
}
