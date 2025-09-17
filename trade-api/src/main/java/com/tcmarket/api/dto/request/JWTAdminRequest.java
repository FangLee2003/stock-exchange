package com.tcmarket.api.dto.request;

import lombok.Getter;

@Getter
public class JWTAdminRequest extends JWTRequest{
    private Integer isAdmin;
}
