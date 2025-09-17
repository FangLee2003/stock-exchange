package com.tcmarket.api.dto.response;

import com.tcmarket.api.enums.TransactionTradeSideEnum;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
public class TransactionTradeResponse {
    private String id;
    private UUID transAcctId;
    private String symbol;
    private Double volume;
    private String side;
    private Double openPrice;
    private Double currentPrice;
    private Double stopLoss;
    private Double takeProfit;
    private Double swap;
    private Double commission;
    private Double profit;
    private Double activationPrice;
    private Timestamp openTime;
    private Timestamp closeTime;
    private String reason;
    private String sideBefore;
    private String createdDate;
    private String updatedDate;
}
