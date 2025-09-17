package com.tcmarket.api.common;

import com.tcmarket.api.common.Header;
import com.tcmarket.api.constants.MessageUnit;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse<T> extends Header {
    private String responseCode;
    private String messageVi;
    private String messageEn;
    private T data;


    public BaseResponse success(){
        return new BaseResponse(MessageUnit.CODE_SUCCESS, MessageUnit.MESSAGE_VI_SUCCESS,MessageUnit.MESSAGE_EN_SUCCESS,null);
    }
    public BaseResponse success(T data){
        return new BaseResponse(MessageUnit.CODE_SUCCESS, MessageUnit.MESSAGE_VI_SUCCESS,MessageUnit.MESSAGE_EN_SUCCESS,data);
    }
    public BaseResponse error(String code,String messageVi,String messageEn,T data){
        return new BaseResponse(code,messageVi,messageEn,data);
    }

}
