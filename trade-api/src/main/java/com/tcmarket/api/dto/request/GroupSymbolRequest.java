package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GroupSymbolRequest {
    private String id;
    private String groupSymbol;
    private String description;
    private String spreadMin;
    private String spreadMax;
    private List<Symbol> listSymbol;
    @Getter
    @Setter
    public static class Symbol{
        private String id;
    }

}
