package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportMonthlyResponse {
    private String transId;
    private Double profitMonth;
    private String date;
    private Double total;
}
