package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;


import java.sql.Timestamp;

@Setter
@Getter
public class UserProfileResponsive {
    private String name;
    private String phoneNumber;
    private String email;
    private String requestIb;
    private Timestamp createdDate;
}
