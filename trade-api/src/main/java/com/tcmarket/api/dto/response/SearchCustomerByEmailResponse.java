package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;
@Getter
@Setter
public class SearchCustomerByEmailResponse {
    private UUID id;
    private String email;
    private String name;
}
