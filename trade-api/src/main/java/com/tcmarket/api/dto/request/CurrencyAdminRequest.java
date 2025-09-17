package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CurrencyAdminRequest {
    private String id;
    private String currency;
    private String amount;
    private String description;
}
