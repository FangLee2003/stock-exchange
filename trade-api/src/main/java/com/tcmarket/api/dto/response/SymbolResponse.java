package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SymbolResponse {
    private String symbol;
    private String fullName;
    private String currencyLogoId;
    private String description;
    private double chp;
    private String type;
    private int spread;
    private double minimumTransactionStep;
    private String createdDate;
    private double minimumOrderSizeInUnits;
    private double ask;
    private String exchange;
    private String baseCurrencyLogoId;
    private String subType;
    private int contractSize;
    private String id;
    private double bid;
    private String logoId;
}
