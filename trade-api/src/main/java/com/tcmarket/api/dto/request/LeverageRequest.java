package com.tcmarket.api.dto.request;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeverageRequest {
    private String id;
    private String leverageCode;
    private String description;
}
