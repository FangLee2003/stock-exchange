package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CustomerRequest {
    private String email;
    private String name;
    private String phone;
    private String country;
    private String city;
    private String district;
    private String address;
    private String identifyNumber;
    private String identifyName;
    private String issuePlace;
    private String issueDate;
    private String frontIdentityImage;
    private String behideIdentityImage;
    List<BankAccountRequest> bankAccountLists;
    List<UsdtAccountRequest> usdtAccountLists;
}
