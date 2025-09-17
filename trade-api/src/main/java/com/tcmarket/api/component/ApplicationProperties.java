package com.tcmarket.api.component;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "bank")
@Getter
@Setter
public class ApplicationProperties {
    private String urlBase;
    private String mId;
    private String tId;
    private String merchantName;
    private String serviceCode;
    private String referenceNumber;
    private String name;
    private String payType;
    private String minAmount;
    private String maxAmount;
    private String equalAmount;
    private String detail1;
    private String detail2;
    private String detail3;
    private String email;
    private String phone;
    private String status;
    private String bankName;
    private String accountNumber;
    private String bin;
}
