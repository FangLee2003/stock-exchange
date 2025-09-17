package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ChangePasswordCustomerRequest {
    private UUID userId;
    private String password;
    private String confirmPassword;
}
