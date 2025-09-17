package com.tcmarket.api.dto.response;

import com.tcmarket.api.dto.request.BankAccountRequest;
import com.tcmarket.api.dto.request.UsdtAccountRequest;
import lombok.Getter;
import lombok.Setter;
import com.tcmarket.api.entity.BankAccount;

import java.sql.Timestamp;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class CustomerByEmailResponse {
    private UUID id;
    private String email;
    private String name;
    private String phone;
    private String linkAvatar;
    private String status;
    private String requestIb;
    private String country;
    private String city;
    private String district;
    private String address;
    private String identifyName;
    private String identifyNumber;
    private String issuePlace;
    private String issueDate;
    private String frontIdentityImage;
    private String behindIdentityImage;
    private String createdDate;
    List<BankAccountRequest> bankAccountLists;
    List<UsdtAccountRequest> usdtAccountLists;

    @Getter
    @Setter
    public static class BankAccountRequest {
        private String bankAccountsId;
        private String bankName;
        private String accountName;
        private String accountNumber;
        private String type;
        private String addressDC;
        private String networkDC;
        private String qrCodeDigital;
        private String createdDate;
        private String updatedDate;
    }

    @Getter
    @Setter
    public static class UsdtAccountRequest {
        private String id;
        private String bankName;
        private String accountName;
        private String accountNumber;
        private String type;
        private String addressDC;
        private String networkDC;
        private String qrCodeDigital;
        private String createdDate;
        private String updatedDate;
    }
}
