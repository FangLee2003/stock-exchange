package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class PaymentHistoryResponse {
    private String id;
    private String date;
    private String paymentType; //BANK,USDT
    private String type; // WITHDRAW,DEPOSIT
    private String amount; // amount va profit
    private String status;
}
