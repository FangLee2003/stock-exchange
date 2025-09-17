package com.tcmarket.websocket.enums;

import lombok.Getter;
import lombok.Setter;

@Getter

public enum TransactionTradeSideEnum {
    BUY("BUY","lệnh mua"),
    SELL("SELL","lệnh bán"),
    BUY_LIMIT("BUY_LIMIT","lệnh chờ mua"),
    SELL_LIMIT("SELL_LIMIT","lệnh chờ bán"),
    CANCEL("CANCEL","lệnh hủy"),
    EDIT("EDIT","lệnh chỉnh sửa")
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
