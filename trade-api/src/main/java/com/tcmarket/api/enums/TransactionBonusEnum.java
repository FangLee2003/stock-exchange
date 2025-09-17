package com.tcmarket.api.enums;

import lombok.Getter;

@Getter
public enum TransactionBonusEnum {
    ADD("ADD","Thưởng tiền tài khoản"),
    DEDUCT("DEDUCT","Phạt tiền tài khoản");
    private String type;
    private String description;

    TransactionBonusEnum(String type, String description) {
        this.type = type;
        this.description = description;
    }
}
