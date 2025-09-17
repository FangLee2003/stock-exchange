package com.tcmarket.api.service.impl;

import com.google.gson.Gson;
import com.tcmarket.api.constants.MessageUnit;
import com.tcmarket.api.dto.request.TotalBalance;
import com.tcmarket.api.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class RedisServiceImp implements RedisService {
    @Value("${redis.expire}")
    private String expireDay;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    private final RedisTemplate<String, String> redisTemplate;

    public RedisServiceImp(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void setValue(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
        redisTemplate.expire(key,Long.parseLong(expireDay), TimeUnit.DAYS);
    }

    @Override
    public Object getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public Boolean containKey(String key) {
        return redisTemplate.hasKey(key);
    }

    @Override
    public TotalBalance getBalanceAccountTransaction(String transId) {
        Object jsonTotalBalance = getValue( transId);
        TotalBalance totalBalance = new Gson().fromJson((String) jsonTotalBalance.toString().replace(MessageUnit.TOTAL_BALANCE,""),TotalBalance.class);
        return  totalBalance;
    }

    @Override
    public Map<String, String> getAllStringData() {
        Set<String> keys = stringRedisTemplate.keys("*");
        List<String> stringValues = stringRedisTemplate.opsForValue().multiGet(keys);
        Map<String, String> stringData = new HashMap<>();
        int i = 0;
        for (String key : keys) {
            stringData.put(key, stringValues.get(i));
            i++;
        }
        return stringData;
    }
}
