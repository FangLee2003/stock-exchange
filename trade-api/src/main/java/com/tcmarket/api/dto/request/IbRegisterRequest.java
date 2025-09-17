package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IbRegisterRequest {
    private String userIb;
    private String idParent;
    private Integer level;
    private Integer price;
    private String type;
    private String email;
    private String userName;
    private String phone;
    private String password;
    private String confirmPassword;
}
