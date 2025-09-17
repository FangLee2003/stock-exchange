package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class VerifyOTPRequest {
    private String email;
    private String otp;
}
