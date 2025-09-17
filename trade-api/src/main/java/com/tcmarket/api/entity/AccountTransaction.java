package com.tcmarket.api.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.tcmarket.api.enums.AccountTransactionEnum;
import com.tcmarket.api.enums.RequestMasterEnum;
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
@Table(name = "account_transaction",schema = "tcmarket")
public class AccountTransaction implements Serializable {
    @Id
    @Column(name = "id")
//    @GeneratedValue(generator = "uuid2")
//    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @Column(name = "transaction_account")
    private String transactionAccount;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "group_id",referencedColumnName = "id")
    private Group group;

    //1 : USD, 2 VND
    @Enumerated(EnumType.STRING)
    @Column(name = "currency")
    private AccountTransactionEnum currency;

    @Column(name = "balance")
    private Double balance;

    @Column(name = "leverage_code")
    private String leverageCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_master")
    private RequestMasterEnum requestMaster;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

    @Column(name = "equity")
    private Double equity;

    @Column(name = "margin")
    private Double margin;

    @Column(name = "credit")
    private Double credit;

    @Column(name = "for_withdrawal")
    private Double forWithdrawal;
}
