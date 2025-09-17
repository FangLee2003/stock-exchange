package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ParentObjectResponse {
    private UUID userId;
    private String name;
    private String email;
}
