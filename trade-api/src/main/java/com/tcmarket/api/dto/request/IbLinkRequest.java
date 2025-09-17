package com.tcmarket.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class IbLinkRequest {
    private String id;
    private UUID userId;
    private UUID userGenId;
    private String createdDate;
    private String deletedDate;
    private String expriedDate;
}
