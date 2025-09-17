package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import java.util.UUID;

@Getter
@Setter
public class SymbolFavourite {
    private UUID id;
    private String fullName;
    private String symbol;
    private String exchange;
    private String logoId;
    private String baseCurrencyLogoId;
    private String currencyLogoId;
    private String description;
    private String type;
    private String subType;
    private Integer contractSize;
    private Double ask;
    private Double bid;
    private Double spread;
    private Double chp;
    private Integer isSymbolFavourite;
}
