package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class DepositAccountTransactionRequest {
    private String transactionCode;
    private UUID transId;
    private Double amount;
    private Double exchangeRate;
    private String imageTransfer;
    private String type; // 1: Bank, 2 : USDT
    private String qrCode;
}
