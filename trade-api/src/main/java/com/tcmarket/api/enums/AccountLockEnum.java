package com.tcmarket.api.enums;

import lombok.Getter;
import lombok.Setter;

@Getter

public enum AccountLockEnum {
    OPEN("OPEN", "Mở tài khoản mới"),
    LOCK("LOCK", "Tài khoản bị khóa");
    private String type;
    private String description;

    AccountLockEnum(String type, String description) {
        this.type = type;
        this.description = description;
    }
    AccountLockEnum() {

    }
}
