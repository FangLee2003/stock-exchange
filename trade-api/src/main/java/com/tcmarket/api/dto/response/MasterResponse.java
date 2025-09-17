package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class MasterResponse {
    private UUID id;
    private UUID userId;
    private String transactionAccount;
    private String requestMaster;
    private String name;
    private String email;
    private String linkAvatar;

    public MasterResponse(UUID id, UUID userId, String transactionAccount, String requestMaster, String name, String email, String linkAvatar) {
        this.id = id;
        this.userId = userId;
        this.transactionAccount = transactionAccount;
        this.requestMaster = requestMaster;
        this.name = name;
        this.email = email;
        this.linkAvatar = linkAvatar;
    }
}
