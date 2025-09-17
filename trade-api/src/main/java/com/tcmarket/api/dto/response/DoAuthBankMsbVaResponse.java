package com.tcmarket.api.dto.response;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class DoAuthBankMsbVaResponse extends PagingBankMsba{
    private String accessToken;
    private String tokenType;

    @Override
    public String toString() {
        return "DoAuthBankMsbVaResponse{" +
                "accessToken='" + accessToken + '\'' +
                ", tokenType='" + tokenType + '\'' +
                '}';
    }
}
