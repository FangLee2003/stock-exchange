package com.tcmarket.api.enums;

import lombok.Getter;

@Getter
public enum BankAccountEnum {
    BANK("BANK", "Loại tài khoản ngân hàng"),
    USDT("USDT", "Loại tài khoản USDT"),
    ADMIN("ADMIN","Loại tài khoản Admin");

    private String type;
    private String decription;
    BankAccountEnum(String type, String decription){
        this.type = type;
        this.decription = decription;
    }

    BankAccountEnum() {

    }
}
