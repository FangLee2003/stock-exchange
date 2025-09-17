package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterRequest {

    private String id;
    private String userIb;
    private String email;
    private String userName;
    private String phone;
    private String password;
    private String confirmPassword;
    private String requestIb;
}
