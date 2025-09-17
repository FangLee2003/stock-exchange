package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetUserDetailResponse {
    private String email;
    private String name;
    private String phone;
    private String country;
    private String city;
    private String state;
    private String address;
    private String identifyNumber;
    private String issuePlace;
    private String issueDate;
    private String frontIdentityImage;
    private String behideIdentityImage;
//    private List<BankAccount> bankAccountList; // list tai khoan rut tien
//    private List<TransactionAccount> transactionAccountList; // list tai khoan giao dich


}
