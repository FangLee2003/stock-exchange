package com.tcmarket.websocket.enums;

import lombok.Getter;

@Getter
public enum ResponseMessageEnum {
    SUCCESS("Success", "Mua bán lệnh thành công"),
    CANCEL("Cancel", "Mua bán lệnh thành công"),
    ERROR("error", "Không đủ margin");
    private String type;
    private String description;

    ResponseMessageEnum(String type, String description) {
        this.type = type;
        this.description = description;
    }
}
