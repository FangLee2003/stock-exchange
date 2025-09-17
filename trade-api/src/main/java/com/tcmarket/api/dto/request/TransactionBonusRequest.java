package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TransactionBonusRequest {
    private UUID id;
    private UUID transId;
    private String currency;
    private String status;
    private Double amount;
    private Double exchangeRate;
    private String createdDate;
}
