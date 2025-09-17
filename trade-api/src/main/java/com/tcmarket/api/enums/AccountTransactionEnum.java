package com.tcmarket.api.enums;

import lombok.Getter;
@Getter
public enum AccountTransactionEnum {
    USD("USD", "Đô la Mỹ"),
    VND("VND", "Việt Nam đồng");
    private String type;
    private String description;

    AccountTransactionEnum(String type, String description) {
        this.type = type;
        this.description = description;
    }
    AccountTransactionEnum() {

    }
}
