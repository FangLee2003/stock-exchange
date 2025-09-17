package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class ListParentResponse {
    private int total;
    private int size;
    private int page;
    private List<ParentObjectResponse> parentObjectResponses;
}
