package com.tcmarket.api.enums;

import lombok.Getter;

@Getter

public enum GroupEnum {
    LIVE("LIVE", "Loại tài khoản chính thức"),
    DEMO("DEMO", "Loại tài khoản dùng thử");
    private String status;
    private String description;
    GroupEnum(String status, String description){
        this.status = status;
        this.description = description;
    }

}
