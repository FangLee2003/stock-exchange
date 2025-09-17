package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
public class ReportProfitResponse {
    private UUID transId;
    private Double balance;
    private Double credit;
    private Double equity;
    private Double freeFunds;
    private Double margin;
    private Double marginLevel;
    private Double profit;
    private Double profitDay;
    private Timestamp createdDate;
}
