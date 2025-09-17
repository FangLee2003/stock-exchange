package com.tcmarket.api.dto.request;

import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.TransactionHistoryEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TransactionHistoryRequest {
    private UUID transId;
    private Double amount;
    private Double beforeAmount;
    private Double afterAmount;
    private Double exchangeRate;
    private String currency;
    private String transType;
}
