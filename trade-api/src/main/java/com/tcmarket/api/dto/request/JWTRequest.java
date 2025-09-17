package com.tcmarket.api.dto.request;

import lombok.Getter;


@Getter
public class JWTRequest {
    private String email;
    private String password;
}
