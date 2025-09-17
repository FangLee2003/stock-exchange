package com.tcmarket.api.dto.request;

import com.tcmarket.api.enums.TransactionTradeSideEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TransactionTradeRequest {
    private String id;
    private String type;
    private UUID transId;
    private Double openPrice;
    private Double stopLoss;
    private Double takeProfit;
    private String side;
    private Integer page;
    private Integer size;
}
