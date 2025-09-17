package com.tcmarket.api.enums;

import lombok.Getter;

@Getter
public enum UserProfilEnum {
    // Type GTTT
    CCCD("CCCD","Căn cước công dân gắn chip"),
    CMT("CMT","Chức minh thư"),
    GTX("GTX","Giấy tờ xe"),
    PASSPORT("PASSPORT","Passport"),
   //thao tac cua admin
    PENDING("PENDING","User gửi ekyc cho admin"),
    APPROVE("APPROVE","Admin xác nhận ekyc"),
    REJECT("REJECT","Admin từ chối ekyc"),

    OLDER("OLDER","Thông tin user cũ");
    private String status;
    private String description;
    UserProfilEnum(String status, String description){
        this.status = status;
        this.description = description;
    }

    UserProfilEnum() {

    }
}
