package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectEKYCRequest {
    private String userProfileId;
    private String reason;
}
