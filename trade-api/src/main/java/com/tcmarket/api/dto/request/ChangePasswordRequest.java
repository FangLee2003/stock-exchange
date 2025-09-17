package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordRequest {

    private String type; //CHANGE , FORGOT
    private String currentPassword;
    private String password;
    private String confirmPassword;
}
