package com.tcmarket.api.component;

import com.google.gson.Gson;
import com.tcmarket.api.constants.MessageUnit;
import com.tcmarket.api.dto.request.TotalBalance;
import com.tcmarket.api.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedisData extends Thread{
    private static final Logger log = LoggerFactory.getLogger(RedisData.class);
    private final RedisService redisService;
    private String key;
    private Double amount;

    public RedisData(RedisService redisService,String key,Double amount) {
        this.redisService = redisService;
        this.key = key;
        this.amount = amount;
    }

    @Override
    public void run() {
        if (redisService.containKey(key)){
            Object jsonWithdraw = redisService.getValue(key);
            log.info("[INFO] [RedisData] [run] tài khoản: " +  key + " data before: "+jsonWithdraw.toString());
            TotalBalance totalBalance = new Gson().fromJson((String) jsonWithdraw.toString().replace(MessageUnit.TOTAL_BALANCE,""), TotalBalance.class);
            totalBalance.updateTotalBalance(amount);
            log.info("[INFO] [RedisData] [run] tài khoản: " +  key + " data after: "+ totalBalance.toString());
            redisService.setValue(key, totalBalance.toString());
        }
    }
}
