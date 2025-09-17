package com.tcmarket.api.dto.response;

import lombok.Data;

@Data
public class GenQrResponse {
    private String code;
    private String desc;
    private QrCode data;
    @Data
    public class QrCode{
        private String qrCode;
        private String qrDataURL;
    }
}
