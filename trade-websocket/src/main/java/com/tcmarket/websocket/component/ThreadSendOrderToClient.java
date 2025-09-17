package com.tcmarket.websocket.component;

import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.WSService;
import com.tcmarket.websocket.service.imp.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ThreadSendOrderToClient extends Thread{

    private static final Logger logger = LoggerFactory.getLogger(ThreadSendOrderToClient.class);
    private final WSService wsService;
    private final FirebaseService firebaseService;

    private  List<Order> orders = new ArrayList<>();
    private final RedisService redisService;

    //Lưu các kết nối với socket
    public  Map<String, String> clientConnections = new ConcurrentHashMap<>();

    private final QueueEntry queueEntry;



    public ThreadSendOrderToClient(WSService wsService, List<Order> orders , Map<String, String> clientConnections, FirebaseService firebaseService, RedisService redisService, QueueEntry queueEntry) {
        this.wsService = wsService;
        this.orders = orders;
        this.clientConnections = clientConnections;
        this.firebaseService = firebaseService;
        this.redisService = redisService;
        this.queueEntry = queueEntry;
    }

    @Override
    public void run() {
        logger.info("[ThreadSendToClient] [run] Gửi về client đang online");
        orders.stream().forEach(order -> {
            if(queueEntry.isCheckOrderExits(order)){
                if(clientConnections.containsKey(order.getTransId())){
                    logger.info("[ThreadSendToClient] [run] clientId: " + this.clientConnections.get(order.getTransId()) + "message: " + order.toString());
                    wsService.notifyUser(this.clientConnections.get(order.getTransId()), HtmlUtils.htmlEscape(order.toString()));
                    logger.info("[ThreadSendToClient] [run] save to Redis!!!!");
                    redisService.setValue(MessageUtils.ORDER_REDIS +":" + order.getSymbol(),order.toString());
                    try {
                        Thread.sleep(500);
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
        });
    }
}
