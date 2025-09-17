package com.tcmarket.api.dto.response;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.tcmarket.api.entity.User;
import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.TransactionHistoryEnum;
import com.tcmarket.api.enums.TransactionRequestEnum;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
public class GetListResponseTransactionRequest {
    private String transactionCode;
    private UUID transId;
    private Double amount;
    private Double exchangeRate;
    private Double exchangeAmount;
    private String imageTransfer;
    private String transactionType;
    private String status;
    private String type;
    private String createdDate;
    private String updatedDate;
    private String accountName;
    private String bankName;
    private String accountNumber;
    private String addressDigitalCurrency;
    private String networkDigitalCurrency;
    private String qrCodeDigital;
    private String transactionAccount;
}
