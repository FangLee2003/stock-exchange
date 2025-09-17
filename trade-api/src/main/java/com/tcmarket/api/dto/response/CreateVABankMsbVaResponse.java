package com.tcmarket.api.dto.response;

import com.tcmarket.api.dto.request.BankMsbVaInfo;
import lombok.Data;

import java.util.List;

@Data
public class CreateVABankMsbVaResponse extends PagingBankMsba{
    public List<BankMsbVaInfo> rows;

    @Override
    public String toString() {
        return "CreateVABankMsbVaResponse{" +
                "rows=" + rows +
                '}';
    }
}
