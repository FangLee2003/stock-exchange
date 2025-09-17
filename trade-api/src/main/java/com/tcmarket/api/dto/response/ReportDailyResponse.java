package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportDailyResponse {
    private String transId;
    private Double profitDay;
    private String date;
}
