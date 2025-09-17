package com.tcmarket.websocket.enums;

import lombok.Getter;

@Getter
public enum RequestMasterEnum {
    INIT("INIT", "Khởi tạo tài khoản mới"),
    REQUEST("REQUEST", "Tạo yêu cầu trở thành Master"),
    APPROVE("APPROVE", "Đồng ý cho phép thành Master"),
    SUCCESS("SUCCESS", "Trở thành Master thành công"),
    CANCEL("CANCEL", "Từ chối trở thành Master"),
    DELETE("DELETE", "Xóa Master");

    private String type;
    private String description;

    RequestMasterEnum(String type, String description) {
        this.type = type;
        this.description = description;
    }
}
