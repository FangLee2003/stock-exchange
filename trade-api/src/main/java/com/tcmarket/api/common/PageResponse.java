package com.tcmarket.api.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageResponse <T>{
    private int total;
    private int page;
    private int size;
    private T list;
}
