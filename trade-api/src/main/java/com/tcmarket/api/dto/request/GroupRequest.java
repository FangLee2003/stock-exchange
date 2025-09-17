package com.tcmarket.api.dto.request;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GroupRequest {
    private String id;
    private String groupName;
    private String initialDeposit;
    private String description;
    private String type;
    private String icon;
}
