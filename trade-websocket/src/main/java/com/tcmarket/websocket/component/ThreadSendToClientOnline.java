package com.tcmarket.websocket.component;

import com.google.gson.Gson;
import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.WSService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.Objects;


public class ThreadSendToClientOnline extends Thread {
    private static final Logger LOG = LoggerFactory.getLogger(ThreadSendToClientOnline.class);
    private final RedisService redisService;
    private final WSService wsService;
    //Lưu các kết nối với socket
    private final QueueEntry queueEntry;

    public ThreadSendToClientOnline(RedisService redisService, WSService wsService, QueueEntry queueEntry) {
        this.redisService = redisService;
        this.wsService = wsService;
        this.queueEntry = queueEntry;

    }

    @Override
    public void run() {
        LOG.info("[UpdateProfitInRedis] [run] gửi total balance to client online");
        while (true) {
            while (this.queueEntry.clientConnections.size() > 0) {
                for (String transId : this.queueEntry.clientConnections.keySet()) {
                    Object jsonTotalProfit = redisService.getValue(MessageUtils.TOTAL_BALANCE_REDIS + ":" + transId);
                    if (Objects.nonNull(jsonTotalProfit)) {
                        TotalBalance totalBalance = new Gson().fromJson((String) jsonTotalProfit.toString().replace(MessageUtils.TOTAL_BALANCE, ""), TotalBalance.class);
                        //  LOG.info("[UpdateProfitInRedis] [totalBalance] transId: "+transId +" totalBalance: " + totalBalance.toString());
                        ThreadSendTotalBalanceToClient threadSendTotalBalanceToClient = new ThreadSendTotalBalanceToClient(wsService, totalBalance, transId, this.queueEntry.clientConnections);
                        threadSendTotalBalanceToClient.start();
                    }
                }
                try {
                    Thread.sleep(1000);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }
        }

    }
}
