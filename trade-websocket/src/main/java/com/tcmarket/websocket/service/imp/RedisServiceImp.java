package com.tcmarket.websocket.service.imp;

import com.google.gson.Gson;
import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.service.RedisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
public class RedisServiceImp implements RedisService {
    @Value("${redis.expire}")
    private String expireDay;
    private final RedisTemplate<String, String> redisTemplate;

    public RedisServiceImp(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void setValue(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
        redisTemplate.expire(key, Long.parseLong(expireDay), TimeUnit.DAYS);
    }

    @Override
    public Object getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public Boolean containKey(String key) {
        return redisTemplate.hasKey(key);
    }

}
