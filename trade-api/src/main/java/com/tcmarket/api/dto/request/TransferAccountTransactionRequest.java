package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TransferAccountTransactionRequest {
    private UUID transIdDebit; //địa chỉ chuyển tiền
    private UUID transIdCredit; // địa chỉ nhận tiện
    private Double amount;
    private Double exchangeRate;
    private String currency;
}
