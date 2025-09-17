package com.tcmarket.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.tcmarket.api.enums.BankAccountAdminEnum;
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
@Table(name = "bank_account_admin",schema = "tcmarket")
@JsonSerialize(include=JsonSerialize.Inclusion.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BankAccountAdmin implements Serializable {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "bank_account")
    private String bankAccount;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "bank_address")
    private String bankAddress;

    @Column(name = "bank_card_image")
    private String bankCardImage;

    @Column(name = "digital_currency")
    private String digitalCurrency;

    //1 : Bank, 2 USDT
    @Enumerated(EnumType.STRING)
    @Column(name = "type_digital_currency")
    private BankAccountAdminEnum typeBankAccountAdmin;

    @Column(name = "address_digital_currency")
    private String addressDigitalCurrency;

    @Column(name = "qr_code_digital_currency")
    private String qrCodeDigitalCurrency;

    @Column(name = "primary_account")
    private Integer primaryAccount;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

    @Column(name = "deleted_date")
    private Timestamp deletedDate;

    @Column(name = "bin")
    private String  bin;

    @Column(name = "expiry_date")
    private Timestamp expiryDate;
}
