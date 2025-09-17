package com.tcmarket.api.dto.response;


import com.tcmarket.api.entity.BankAccount;
import com.tcmarket.api.entity.UserProfile;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.*;

@Getter
@Setter
public class UserDetailResponse {
    private UUID id;
    private String email;
    private String name;
    private String phoneNumber;
    private Timestamp verifyOTP;
    private String requestIb;
    private Integer isAdmin;
    private String linkAvatar;
    private String createdDate;
    private String updatedDate;

    private UserProfile userProfile;
    private List<BankAccount> bankAccounts; // list tai khoan rut tien
    private List<TransactionAccount> transactionAccounts; // list tai khoan giao dich
    private Double exchangeRate;

    @Getter
    @Setter
    public static class UserProfile {
        private UUID id;
        private String country;
        private String city;
        private String district;
        private String address;
        private String typeIdentity;
        private String identifyName;
        private String identifyNumber;
        private String issuePlace;
        private String issueDate;
        private String frontIdentityImage;
        private String behideIdentityImage;
        private String verifyIdentity;
        private String createdDate;
        private String updatedDate;
    }
    @Getter
    @Setter
    public static class BankAccount {
        private String id;
        private String bankName;
        private String accountName;
        private String accountNumber;
        private String typeBankAccount;
        private String addressDigitalCurrency;
        private String networkDigitalCurrency;
        private String qrCodeDigital;
        private String createdDate;
        private String updatedDate;
    }
    @Getter
    @Setter
    public static class TransactionAccount {

        private UUID id;

        private String transactionAccount;

        private String groupName;
        private String groupType;
        private String groupIcon;
        private String currency;

        private Double balance;

        private String leverageCode;

        private String requestMaster;

        private Double equity;

        private Double margin;

        private Double credit;

        private Double forWithdrawal;
        private String createdDate;

        private String updatedDate;
        private Double freeFunds;
        private Double marginLevel;

        List<Payment> payments;

    }
    @Getter
    @Setter
    public static class Payment {
        private String paymentContextVi;
        private String paymentContextEn;
        private String createDate;
        private String amount; // +/- amount
        private String currency;

        public Payment(String paymentContextVi, String paymentContextEn, String createDate, String amount, String currency) {
            this.paymentContextVi = paymentContextVi;
            this.paymentContextEn = paymentContextEn;
            this.createDate = createDate;
            this.amount = amount;
            this.currency = currency;
        }
    }

}
