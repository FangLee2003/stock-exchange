package com.tcmarket.api.dto.request;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class DoAuthBankMsbVaRequest {
    private String mId;
    private String tId;

    @Override
    public String toString() {
        return "{" +
                "\"mId\":\"" + mId + '\"' +
                ", \"tId\":\"" + tId + '\"' +
                '}';
    }
}
