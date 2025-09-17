package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HandlerTransactionRequest {
    private String transactionCode;
    private String type; // approve, reject,revert
}
