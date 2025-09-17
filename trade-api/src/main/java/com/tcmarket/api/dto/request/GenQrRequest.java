package com.tcmarket.api.dto.request;

import lombok.Data;

@Data
public class GenQrRequest {
    private String accountNo;
    private String accountName;
    private String acqId;
    private String amount;
    private String addInfo;
    private String format;
    private String template;

    @Override
    public String toString() {
        return "GenQrRequest{" +
                "accountNo='" + accountNo + '\'' +
                ", accountName='" + accountName + '\'' +
                ", acqId='" + acqId + '\'' +
                ", amount='" + amount + '\'' +
                ", addInfo='" + addInfo + '\'' +
                ", format='" + format + '\'' +
                ", template='" + template + '\'' +
                '}';
    }
}
