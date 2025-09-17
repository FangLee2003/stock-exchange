package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsdtAccountAminResponse {
    private String digitalCurrency;
    private String qrCodeDigitalCurrency;
    private String transactionCode;
}
