package com.tcmarket.api.dto.response;

import com.tcmarket.api.entity.BankAccount;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class WithdrawBankAccountResponse {
    private String transactionCode;
    private List<BankAccount> listBankAccounts;
}
