package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TcmarketParamRequest {
    private UUID id;
    private String tcmarketKey;
    private String tcmarketValue;
    private String tcmarketDescription;
}