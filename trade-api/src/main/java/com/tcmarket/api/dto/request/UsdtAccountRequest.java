package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsdtAccountRequest {
    private String id;
    private String addressDigitalCurrency;
    private String networkDigitalCurrency;
    private String qrCodeDigital;
}
