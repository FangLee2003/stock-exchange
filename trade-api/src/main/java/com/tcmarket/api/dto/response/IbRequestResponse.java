package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
public class IbRequestResponse {
    private UUID id;
    private String name;
    private String phoneNumber;
    private String email;
    private String requestIb;
    private String createdDate;
    private String updatedDate;
    private String linkAvatar;
}
