package com.tcmarket.api.entity;

import com.tcmarket.api.enums.BankAccountAdminEnum;
import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.TransactionHistoryEnum;
import com.tcmarket.api.enums.TransactionRequestEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "transaction_request", schema = "tcmarket")
public class TransactionRequest {
    @Id
    @Column(name = "transaction_code")
    private String transactionCode;

    @Column(name = "trans_id")
    private UUID transId;

    @Column(name = "amount")
    private Double amount;

    @Column(name = "exchange_rate")
    private Double exchangeRate;
    @Column(name = "exchange_amount")
    private Double exchangeAmount;

    @Column(name = "image_transfer")
    private String imageTransfer;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type")
    private TransactionHistoryEnum transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TransactionRequestEnum status;

    //1 : Bank, 2 USDT
    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private BankAccountEnum type;


    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

    @Column(name = "bank_account_id")
    private UUID bankAccountId;
}
