package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;

@Getter
@Setter
public class GroupAdminResponse {
    private String id;
    private String groupName;
    private String initialDeposit;
    private String description;
    private String type;
    private String icon;
    private String createdDate;
    private String updatedDate;
}
