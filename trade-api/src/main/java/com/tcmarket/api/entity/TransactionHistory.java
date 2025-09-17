package com.tcmarket.api.entity;

import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.TransactionHistoryEnum;
import com.tcmarket.api.enums.UserProfilEnum;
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
@Table(name = "transaction_history", schema = "tcmarket")
public class TransactionHistory {
    @Id
    @Column(name = "id")
    private UUID id; // abvv-uajah-99788-999


    //account transaction
    @Column(name = "trans_id")
    private UUID transId;

    @Column(name = "ft")
    private String ft; //FT000000000000001

    //so tien duoc cong/tru vao tai khoan
    @Column(name = "amount")
    private Double amount;

    //so tien truoc truoc thay doi
    @Column(name = "before_amount")
    private Double beforeAmount;

    //so tien sau khi thay doi
    @Column(name = "after_amount")
    private Double afterAmount;

    //so tien sau khi thay doi
    @Column(name = "exchange_rate")
    private Double exchangeRate;  //USD = ? VND

    //so tien sau khi thay doi
    @Enumerated(EnumType.STRING)
    @Column(name = "currency")
    private BankAccountEnum currency; // USD,VND

    //deposit,widthdraw, buy,sell,internal,bonus
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type")
    private TransactionHistoryEnum transType;

    @Column(name = "created_date")
    private Timestamp createdDate;

}
