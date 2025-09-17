package com.tcmarket.api.dto.request;


import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class UserProfileRequest {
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
