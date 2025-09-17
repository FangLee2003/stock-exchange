package com.tcmarket.websocket.component;

import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.controller.MessageController;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ThreadOrderToRedis extends Thread {
    private final Logger LOG = LoggerFactory.getLogger(ThreadOrderToRedis.class);
    private final Order order;
    private final RedisService redisService;

    public ThreadOrderToRedis(Order order, RedisService redisService) {
        this.order = order;
        this.redisService = redisService;
    }

    @Override
    public void run() {
        LOG.info("[ThreadOrderToRedis] [getPrivateMessage] saveOrderToRedis!!");
        redisService.setValue(MessageUtils.ORDER_REDIS + ":" + order.getSymbol() +":" + order.getId(),order.toString());
    }
}
