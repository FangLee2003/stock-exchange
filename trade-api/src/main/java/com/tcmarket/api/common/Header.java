package com.tcmarket.api.common;

import lombok.Data;

@Data
public class Header {
    private String tradeId;
    private String tradeTime;
    private String context;
}
