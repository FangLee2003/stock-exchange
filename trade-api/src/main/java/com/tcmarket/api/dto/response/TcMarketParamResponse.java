package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TcMarketParamResponse {
    private UUID id;
    private String tcmarketKey;
    private String tcmarketValue;
    private String tcmarketDescription;
    private String createdDate;
    private String updatedDate;
}
