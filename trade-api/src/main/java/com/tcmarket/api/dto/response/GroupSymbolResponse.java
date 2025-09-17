package com.tcmarket.api.dto.response;

import com.tcmarket.api.entity.GroupMapSymbol;
import com.tcmarket.api.entity.Symbol;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class GroupSymbolResponse {
    private UUID id;
    private String groupSymbol;
    private String description;
    private Integer spreadMin;
    private Integer spreadMax;
    private String createdDate;
    private String updatedDate;

    Set<GroupMapSymbol> groupMapSymbolSet;
}
