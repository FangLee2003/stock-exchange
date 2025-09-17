package com.tcmarket.api.enums;

import lombok.Getter;

@Getter
public enum BankAccountAdminEnum {
    BANK("BANK", "Loại tài khoản ngân hàng"),
    USDT("USDT", "Loại tài khoản USDT");
    private String type;
    private String description;
    BankAccountAdminEnum(String type, String description){
        this.type = type;
        this.description = description;
    }

    BankAccountAdminEnum() {

    }
}
