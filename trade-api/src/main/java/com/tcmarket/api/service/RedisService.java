package com.tcmarket.api.service;

import com.tcmarket.api.dto.request.TotalBalance;
import org.springframework.stereotype.Service;

import java.util.Map;

public interface RedisService {
    void setValue(String key, String value);

    Object getValue(String key);


    public Boolean containKey(String key);

    TotalBalance getBalanceAccountTransaction(String transId);

    Map<String, String> getAllStringData();
}
