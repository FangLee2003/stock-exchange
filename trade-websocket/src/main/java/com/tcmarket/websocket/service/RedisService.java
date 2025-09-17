package com.tcmarket.websocket.service;

public interface RedisService {
    void setValue(String key, String value);

    Object getValue(String key);
    public Boolean containKey(String key);
}
