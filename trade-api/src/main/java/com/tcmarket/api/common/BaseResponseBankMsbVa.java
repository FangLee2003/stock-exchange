package com.tcmarket.api.common;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
@Data
public class BaseResponseBankMsbVa<T> {
   private RespMessage respMessage;
   private T respDomain;


    @Data
    public class RespMessage{
        private String respCode;
        private String respDesc;

    }

    @Override
    public String toString() {
        return "BaseResponseBankMsbVa{" +
                "respMessage=" + respMessage +
                ", respDomain=" + respDomain +
                '}';
    }
}

