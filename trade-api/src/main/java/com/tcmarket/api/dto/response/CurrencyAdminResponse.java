package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CurrencyAdminResponse {
    private UUID id;
    private String currency;
    private String amount;
    private String description;
    private String createdDate;
    private String updatedDate;
}
