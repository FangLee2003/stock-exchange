package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendContactRequest {
    private String name;
    private String email;
    private String message;
}
