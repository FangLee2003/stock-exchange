package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;
@Getter
@Setter
public class PaymentHistoryRequest {
    private UUID transId;
    private Integer size;
    private Integer page;
}
