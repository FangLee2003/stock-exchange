package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SymbolRequest {
    private String fullName;
    private String exchange;
    private String logoId;
    private String baseCurrencyLogoId;
    private String currencyLogoId;
    private String description;
    private String type;
    private String subType;
    private String contractSize;
    private String ask;
    private String bid;
}
