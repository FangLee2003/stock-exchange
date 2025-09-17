package com.tcmarket.api.enums;

import lombok.Getter;

@Getter
public enum TransactionTradeSideEnum {
    BUY("BUY","lệnh mua"),
    SELL("SELL","lệnh bán"),
    BUY_LIMIT("BUY_LIMIT","lệnh chờ mua"),
    SELL_LIMIT("SELL_LIMIT","lệnh chờ bán"),
    CANCEL("CANCEL","lệnh hủy")
    ;
    public String side;
    public String description;

    TransactionTradeSideEnum(String side, String description) {
        this.side = side;
        this.description = description;
    }
    TransactionTradeSideEnum() {
    }
}
