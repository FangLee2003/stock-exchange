package com.tcmarket.api.dto.request;

import com.tcmarket.api.entity.GroupSymbol;
import com.tcmarket.api.entity.Symbol;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class SymbolJoinGroupRequest {
    private UUID id;
    private UUID groupSymbol;
    List<UUID> symbol;
    private String createdDate;
    private String deletedDate;
}
