package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationFromBankRequest {
    private String tranSeq;
    private String vaCode;
    private String vaNumber ;
    private String vaName;
    private String fromAccountName;
    private String fromAccountNumber;
    private String toAccountName;
    private String toAccountNumber;
    private String tranAmount;
    private String tranRemark;
    private String tranDate;
    private String signature;
}
