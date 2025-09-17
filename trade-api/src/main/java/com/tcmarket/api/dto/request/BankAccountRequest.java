package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountRequest {
    private String id;
    private String bankName;
    private String accountName;
    private String accountNumber;
    private String confirmAccountNumber;
}
