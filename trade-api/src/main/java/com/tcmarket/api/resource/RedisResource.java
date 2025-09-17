package com.tcmarket.api.resource;

import com.tcmarket.api.service.RedisService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/redis")
public class RedisResource {
    private RedisService redisService;

    public RedisResource(RedisService redisService) {
        this.redisService = redisService;
    }
//    public RedisResource() {
//    }

    @PostMapping("/{key}")
    public String setValue(@PathVariable String key, @RequestBody String value) {
        redisService.setValue(key, value);
        return "Done!!!";
    }
    @GetMapping("/{key}")
    public Object getValue(@PathVariable String key) {
        return redisService.getValue(key);
    }
    @GetMapping("/all-string-data")
    public Map<String, String> getAllStringData() {
        return redisService.getAllStringData();
    }
}
