package com.tcmarket.websocket.component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.service.RedisService;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;

import org.springframework.web.client.RestTemplate;

import java.util.*;


public class ThreadChpToRedis extends Thread {
//    @Value("${market.url}")
//    private String url;

    private final RedisService redisService;
    private final StringRedisTemplate redisTemplate;

    public ThreadChpToRedis(RedisService redisService, StringRedisTemplate redisTemplate) {
        this.redisService = redisService;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void run() {
        while (true) {
            // Goi ben trading view
            RestTemplate restTemplate = new RestTemplate();
            String url = "http://68.183.236.131:5000/scan/market_data";
//            System.out.println(url);
            String jsonData = restTemplate.getForObject(url, String.class);

            //Lưu data lên redis
            ObjectMapper objectMapper = new ObjectMapper();
            List<Map<String, Object>> dataList = null;
            try {
                dataList = objectMapper.readValue(jsonData, new TypeReference<List<Map<String, Object>>>() {
                });
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
            processAndUpdateData(dataList);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void processAndUpdateData(List<Map<String, Object>> dataList) {
        for (Map<String, Object> data : dataList) {
            String exchange = Objects.toString(data.get("exchange"), "");
            String name = Objects.toString(data.get("name"), "");
            String key = String.format(MessageUtils.FIELD_TCMARKET_REDIS + ":" + "%s:%s:chp", exchange, name);

            Double change = Double.valueOf(Objects.toString(data.get("change"), "0.0"));
            String redisValue = redisTemplate.opsForValue().get(key);

            if (redisValue == null || !redisValue.equals(String.valueOf(change))) {
                redisTemplate.opsForValue().set(key, String.valueOf(change));
            }
        }
    }
}
