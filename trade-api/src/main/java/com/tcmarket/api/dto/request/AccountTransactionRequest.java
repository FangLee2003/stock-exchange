package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AccountTransactionRequest {
    private UUID userId;
    private String groupId;
    private String transTranId;
    private String leverageCode;
    private String requestMaster;
    private Double exchangeRate;
}
