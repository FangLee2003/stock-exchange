package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class BankAccountAdminResponse {
    private UUID id;
    private String bankAccount;
    private String bankName;
    private String bankAddress;
    private String bankCardImage;
    private String digitalCurrency;
    private String typeBankAccountAdmin;
    private String addressDigitalCurrency;
    private String qrCodeDigitalCurrency;
    private String accountNumber;
    private Integer primaryAccount;
    private String createdDate;
    private String updatedDate;
}
