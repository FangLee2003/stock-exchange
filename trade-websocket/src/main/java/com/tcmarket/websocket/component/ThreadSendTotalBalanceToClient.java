package com.tcmarket.websocket.component;

import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.service.WSService;
import com.tcmarket.websocket.service.imp.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ThreadSendTotalBalanceToClient extends Thread {
    private static final Logger logger = LoggerFactory.getLogger(ThreadSendOrderToClient.class);
    private final WSService wsService;
    private String transactionsId;

    private TotalBalance totalBalance;

    //Lưu các kết nối với socket
    public Map<String, String> clientConnections;


    public ThreadSendTotalBalanceToClient(WSService wsService, TotalBalance totalBalance, String transactionsId, Map<String, String> clientConnections) {
        this.wsService = wsService;
        this.totalBalance = totalBalance;
        this.clientConnections = clientConnections;
        this.transactionsId = transactionsId;
    }

    @Override
    public void run() {

        if (clientConnections.containsKey(transactionsId)) {
            logger.info("[ThreadSendTotalBalanceToClient] [run] Gửi về client đang online");
            logger.info("[ThreadSendTotalBalanceToClient] [run] transId: " + transactionsId + " total balance: " + totalBalance.toString());
            wsService.notifyUser(this.clientConnections.get(transactionsId), totalBalance.toString());
        }

    }
}
