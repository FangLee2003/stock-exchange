package com.tcmarket.api.common;


import com.tcmarket.api.common.Header;
import lombok.Data;

@Data
public class BaseRequest<T> extends Header {
    private T content;
}
