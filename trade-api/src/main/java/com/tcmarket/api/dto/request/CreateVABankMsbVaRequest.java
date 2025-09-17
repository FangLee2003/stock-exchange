package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class CreateVABankMsbVaRequest{
    private String mId;
    private String tId;
    private String merchantName;
    private String serviceCode;
    private String tokenKey;
    private List<BankMsbVaInfo> rows;

    @Override
    public String toString() {
        return "{" +
                "\"mId\":\"" + mId + '\"' +
                ", \"tId\":\"" + tId + '\"' +
                ", \"merchantName\":\"" + merchantName + '\"' +
                ", \"serviceCode\":\"" + serviceCode + '\"' +
                ", \"tokenKey\":\"" + tokenKey + '\"' +
                ", \"rows\": " + rows +
                '}';
    }
}
