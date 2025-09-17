package com.tcmarket.websocket.component;

import com.google.gson.Gson;

import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.dto.VolumeTotal;
import com.tcmarket.websocket.enums.TransactionTradeSideEnum;
import com.tcmarket.websocket.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.stream.Collectors;

public class RedisData extends Thread {
    private static final Logger log = LoggerFactory.getLogger(RedisData.class);
    private final RedisService redisService;
    private final QueueEntry queueEntry;
    private String key;
    private Double balance;
    private Order order;


    public RedisData(RedisService redisService, QueueEntry queueEntry, String key, Double balance, Order order) {
        this.redisService = redisService;
        this.queueEntry = queueEntry;
        this.key = key;
        this.balance = balance;
        this.order = order;
    }

    @Override
    public void run() {
        if (redisService.containKey(key)) {
            // Tính toán margin
            Double marginCurrent = 0.0;
            Object jsonWithdraw = redisService.getValue(key);
            log.info("[INFO] [RedisData] [run] tài khoản: " + key + " data before: " + jsonWithdraw.toString());
            TotalBalance totalBalance = new Gson().fromJson((String) jsonWithdraw.toString().replace(MessageUtils.TOTAL_BALANCE, ""), TotalBalance.class);
            PriorityBlockingQueue<VolumeTotal> volumeTotals = this.queueEntry.queueMapVolumeTotal.get(order.getTransId());
            if (Objects.nonNull(volumeTotals)) {
                List<VolumeTotal> volumeTotal = volumeTotals.stream().filter(volumeTotal1 -> volumeTotal1.getSymbol().equals(order.getSymbol())).collect(Collectors.toList());
                if (!volumeTotal.isEmpty()) {
                    volumeTotals.removeAll(volumeTotal);
                    Double volumeNew = volumeTotal.get(0).getVolume() - order.getVolume();
                    if (volumeNew != 0.0) {
                        volumeTotal.get(0).setVolume(volumeNew);
                        volumeTotal.get(0).setMargin(volumeTotal.get(0).getMargin() + marginCurrent);
                        volumeTotals.addAll(volumeTotal);
                    }
                }
                this.queueEntry.putQueueMapVolumeTotal(order.getTransId(), volumeTotals);

                DoubleSummaryStatistics summaryStatisticsMargin = volumeTotals.stream().mapToDouble((o) -> Math.abs(o.getMargin())).summaryStatistics();
                marginCurrent = summaryStatisticsMargin.getSum();
            }
            totalBalance.updateTotalBalance(balance, marginCurrent,order);
            log.info("[INFO] [RedisData] [run] tài khoản: " + key + " data after: " + totalBalance.toString());
            redisService.setValue(key, totalBalance.toString());
        }
    }
}
