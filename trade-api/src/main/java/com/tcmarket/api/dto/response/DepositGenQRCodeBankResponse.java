package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class DepositGenQRCodeBankResponse {
    private String accountName;
    private String qrCode;
    private String bankName;
    private String amount;
    private String exchangeRate;
    private String transactionCode;
    private String accountNumber;
}
