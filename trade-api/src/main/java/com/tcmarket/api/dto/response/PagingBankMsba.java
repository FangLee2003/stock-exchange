package com.tcmarket.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PagingBankMsba {
    private Integer page;
    private Integer totalPages;

    @Override
    public String toString() {
        return "PagingBankMsba{" +
                "page=" + page +
                ", totalPages=" + totalPages +
                '}';
    }
}
