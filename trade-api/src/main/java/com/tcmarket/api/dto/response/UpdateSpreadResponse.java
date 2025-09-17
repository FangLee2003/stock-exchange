package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UpdateSpreadResponse {
    private String idSymbol;
    private String spread;
}
