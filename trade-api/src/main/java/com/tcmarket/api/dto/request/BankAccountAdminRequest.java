package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountAdminRequest {
    private String id;
    private String bankAccount;
    private String bankName;
    private String accountNumber;
    private String bankAddress;
    private String bankCardImage;
    private String digitalCurrency;
    private String addressDigitalCurrency;
    private String qrCodeDigitalCurrency;
    private Integer primaryAccount;

    private String typeBankAccountAdmin;
}
