package com.tcmarket.api.entity;

import com.tcmarket.api.enums.AccountTransactionEnum;
import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.TransactionBonusEnum;
import com.tcmarket.api.enums.TransactionRequestEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "transaction_bonus", schema = "tcmarket")
public class TransactionBonus{
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "trans_id")
    private UUID transId;

    @Column(name = "amount")
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency")
    private AccountTransactionEnum currency;

    @Column(name = "exchange_rate")
    private Double exchangeRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TransactionBonusEnum status;

    @Column(name = "created_date")
    private Timestamp createdDate;
}
