package com.tcmarket.api.enums;

import lombok.Getter;

@Getter
public enum IbRequestEnum {
    INIT("INIT", "Khởi tạo tài khoản mới"),
    REQUEST("REQUEST", "Tạo yêu cầu trở thành Ib"),
    SUCCESS("SUCCESS", "Trở thành Ib thành công"),
    APPROVE("APPROVE", "Đồng ý cho phép thành Ib"),
    CANCEL("CANCEL", "Từ chối trở thành Ib"),
    DELETE("DELETE", "Xóa Ib");

    private String type;
    private String description;

    IbRequestEnum(String type, String description) {
        this.type = type;
        this.description = description;
    }
}
