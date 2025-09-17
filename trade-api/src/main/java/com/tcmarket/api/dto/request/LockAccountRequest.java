package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LockAccountRequest {
    private String email;
    private String type; // OPEN, LOCK
}
