package com.tcmarket.api.dto.request;

import lombok.Data;

@Data
public class BankMsbVaInfo {
    private String accountNumber;
    private String referenceNumber;
    private String name;
    private String payType;
    private String maxAmount;
    private String minAmount;
    private String equalAmount;
    private String detail1;
    private String detail2;
    private String detail3;
    private String email;
    private String phone;
    private String expiryDate;
    private String status;

    //Response trả ra thêm
    private String serviceCode;
    private String responseCode;
    private String responseDesc;

    @Override
    public String toString() {
        return "{" +
                "\"accountNumber\":\"" + accountNumber + '\"' +
                ", \"referenceNumber\":\"" + referenceNumber + '\"' +
                ", \"name\":\"" + name + '\"' +
                ", \"payType\":\"" + payType + '\"' +
                ", \"maxAmount\":\"" + maxAmount + '\"' +
                ", \"minAmount\":\"" + minAmount + '\"' +
                ", \"equalAmount\":\"" + equalAmount + '\"' +
                ", \"detail1\":\"" + detail1 + '\"' +
                ", \"detail2\":\"" + detail2 + '\"' +
                ", \"detail3\":\"" + detail3 + '\"' +
                ", \"email\":\"" + email + '\"' +
                ", \"phone\":\"" + phone + '\"' +
                ", \"expiryDate\":\"" + expiryDate + '\"' +
                ", \"status\":\"" + status + '\"' +
                '}';
    }

}
