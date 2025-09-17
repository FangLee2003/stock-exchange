package com.tcmarket.websocket.controller;

import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/redis/operations")
public class RedisController {
    @Autowired
    private RedisService redisService;

    @PostMapping("/{key}")
    public String setValue(@PathVariable String key, @RequestBody TotalBalance value) {
        redisService.setValue(key, value.toString());
        return "Done!!!";
    }

    @GetMapping("/{key}")
    public Object getValue(@PathVariable String key) {
        return redisService.getValue(key);
    }
}
