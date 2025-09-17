package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class SymbolFavouritesRequest {
    private UUID transId;
    private UUID symbolId;
}
