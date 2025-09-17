package com.tcmarket.websocket.component;

import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.TradingViewData;
import com.tcmarket.websocket.service.RedisService;

public class ThreadUpdatePriceToRedis extends Thread {
    private final TradingViewData data;

    private final RedisService redisService;


    public ThreadUpdatePriceToRedis(TradingViewData data, RedisService redisService) {
        this.data = data;
        this.redisService = redisService;
    }

    @Override
    public void run() {

        if (data.getBid() != null) {
            //   logger.warn("[ThreadUpdatePriceToRedis] [run] data price received : " + data.toString());

            redisService.setValue(MessageUtils.FIELD_TCMARKET_REDIS + ":" + data.getExchange() + ":" + data.getSymbol() + ":" + MessageUtils.CODE_BID_IN_TRADING_VIEW, data.getBid().toString());
//            redisService.setValue(data.getExchange() + ":" + data.getSymbol() + ":" + MessageUtils.CODE_ASK_IN_TRADING_VIEW, data.getAsk().toString());
        }

    }
}
