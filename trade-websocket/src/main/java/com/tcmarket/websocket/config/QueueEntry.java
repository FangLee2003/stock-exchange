package com.tcmarket.websocket.config;

import com.tcmarket.websocket.component.ThreadSendOrderToClient;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.VolumeTotal;
import com.tcmarket.websocket.enums.TransactionTradeSideEnum;
import com.tcmarket.websocket.reponsitory.VolumeTotalRepository;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.TradeService;
import com.tcmarket.websocket.service.WSService;
import com.tcmarket.websocket.service.imp.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Configuration
public class QueueEntry {
    private static final Logger logger = LoggerFactory.getLogger(QueueEntry.class);

    //Lưu các kết nối với socket
    public static final Map<String, String> clientConnections = new ConcurrentHashMap<>();

    //Lưu các lệnh đang chạy trade trạng thái open order
    public static final Map<String, PriorityBlockingQueue<Order>> queueMapOpenOder = new ConcurrentHashMap<String, PriorityBlockingQueue<Order>>();

    //Lưu các lệnh đang chạy trade trạng thái pending order
    public static final PriorityBlockingQueue<Order> queueMapPendingOrder = new PriorityBlockingQueue<>();
    //Lưu volume của từng mã lệnh mua bán
    public static final Map<String, PriorityBlockingQueue<VolumeTotal>> queueMapVolumeTotal = new ConcurrentHashMap<>();


    @Autowired
    private TradeService tradeService;

    @Autowired
    private WSService wsService;

    @Autowired
    private FirebaseService firebaseService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private VolumeTotalRepository volumeTotalRepository;

    public void putClientConnections(String transactionId, String sessionId) {

        synchronized (this.clientConnections) {
            this.clientConnections.put(transactionId, sessionId);
        }
        logger.info("[QueueEntry] [putClientConnections] size after clientConnections: " + this.clientConnections.size());

    }

    public void popClientConnections(String sessionId) {

        synchronized (this.clientConnections) {
            for (String key : this.clientConnections.keySet()) {
                if (this.clientConnections.get(key).equals(sessionId)) {
                    this.clientConnections.remove(key);
                    break;
                }
            }
        }
        logger.info("[QueueEntry] [popClientConnections] size after clientConnections: " + this.clientConnections.size());
    }

    public void putQueueMapOpenOder(String code, Order order) {

        synchronized (this.queueMapOpenOder) {
            PriorityBlockingQueue<Order> priorityBlockingQueue = new PriorityBlockingQueue<>();
            if (this.queueMapOpenOder.containsKey(code)) {
                priorityBlockingQueue = this.queueMapOpenOder.get(code);
            }
            priorityBlockingQueue.add(order);
            this.queueMapOpenOder.put(code, priorityBlockingQueue);

            int countOrder = 0;

            for (String key : queueMapOpenOder.keySet()) {
                countOrder += queueMapOpenOder.get(key).size();
            }
            logger.info("[QueueEntry] [putQueueMapOpenOder] after size order in queueMapOpenOder: " + countOrder);
        }


    }

    // Remove theo order trong PriorityBlockingQueue
    public void removeQueueMapOpenOder(String code, Order order) {

        synchronized (this.queueMapOpenOder) {
            PriorityBlockingQueue<Order> priorityBlockingQueue = new PriorityBlockingQueue<>();
            if (this.queueMapOpenOder.containsKey(code)) {
                priorityBlockingQueue = this.queueMapOpenOder.get(code);
            }
            Order orderRemove = priorityBlockingQueue.stream().filter(order1 -> order.getId().equals(order1.getId())).findFirst().get();
            if (Objects.nonNull(orderRemove)) {
                priorityBlockingQueue.remove(orderRemove);
            }

        }
        int countOrder = 0;

        for (String key : queueMapOpenOder.keySet()) {
            countOrder += queueMapOpenOder.get(key).size();
        }

        logger.info("[QueueEntry] [removeQueueMapOpenOder] size after queueMapOpenOder: " + countOrder);
    }


    public void putQueueMapPendingOrder(Order order) {

        synchronized (this.queueMapPendingOrder) {

            this.queueMapPendingOrder.add(order);
            logger.info("[QueueEntry] [putQueueMapPendingOder] size after queueMapPendingOrder: " + this.queueMapPendingOrder.size());
        }

    }

    public void removeQueueMapPendingOder(Order order) {

        synchronized (this.queueMapPendingOrder) {
            Order orderRemove = this.queueMapPendingOrder.stream().filter(order1 -> order1.getId().equals(order.getId())).findFirst().get();
            if (Objects.nonNull(orderRemove)) {
                this.queueMapPendingOrder.remove(orderRemove);
            }
            logger.info("[QueueEntry] [removeQueueMapPendingOder] size after queueMapPendingOrder: " + this.queueMapPendingOrder.size());
        }

    }

    //Count order in queueMapOpenOder
    public void updatePriceOpenOrder(String symbolCode, Double bid) {
        AtomicReference<Double> currentPrice = new AtomicReference<>(0.0d);
        synchronized (this.queueMapOpenOder) {

            if (this.queueMapOpenOder.containsKey(symbolCode)) {

                PriorityBlockingQueue<Order> orderQueue = this.queueMapOpenOder.get(symbolCode);

                orderQueue.stream().forEach(order -> {
                    if (TransactionTradeSideEnum.BUY.getSide().equals(order.getSide().toUpperCase())) {
                        currentPrice.set(bid);
                    }
                    if (TransactionTradeSideEnum.SELL.getSide().equals(order.getSide().toUpperCase())) {
                        Double spread = 0.0;
                        String keySpread = MessageUtils.FIELD_TCMARKET_REDIS + ":" + order.getSymbol() + ":" + MessageUtils.CODE_SPREAD_IN_TRADING_VIEW;
                        if (redisService.containKey(keySpread)) {
                            spread = Double.parseDouble((String) redisService.getValue(keySpread));
                        }
                        currentPrice.set(bid + spread);
                    }
                    order.updatePrice(currentPrice.get());
                });
                List<Order> matchPrice = orderQueue.stream().filter(order -> order.getTakeProfit().equals(currentPrice) || order.getStopLoss().equals(currentPrice)).collect(Collectors.toList());
                if (!matchPrice.isEmpty()) {
                    // Xóa những order khớp với giá take profit and stop loss
                    orderQueue.removeAll(matchPrice);
                    //update database
                    List<Order> orderUpdate = tradeService.updateTransactionTradeListOrder(matchPrice);
                    if (orderUpdate.isEmpty()) {
                        logger.error("[QueueEntry] [updatePriceOpenOrder] Xử lý lưu database bị lỗi");
                        orderUpdate.addAll(matchPrice);
                    }
//                    else {
//
//                        // Thread trả về hệ thống va luu len firebase
//                        ThreadSendOrderToClient threadSendOrderToClient = new ThreadSendOrderToClient(wsService, orderUpdate, clientConnections, firebaseService, redisService, queueEntry);
//                        threadSendOrderToClient.start();
//                    }

                }

                logger.info("[QueueEntry] [updatePriceOpenOrder] after update price in size order in queueMapOpenOder: " + orderQueue.size());
            }

        }

    }

    public void updatePricePendingOrder(String symbolCode, Double bid) {


        synchronized (this.queueMapPendingOrder) {
            AtomicReference<Double> currentPrice = new AtomicReference<>(0.0d);
            this.queueMapPendingOrder.stream().forEach(order -> {
                if (TransactionTradeSideEnum.BUY.getSide().equals(order.getSide().toUpperCase())) {
                    currentPrice.set(bid);
                }
                if (TransactionTradeSideEnum.SELL.getSide().equals(order.getSide().toUpperCase())) {
                    Double spread = 0.0;
                    String keySpread = MessageUtils.FIELD_TCMARKET_REDIS + ":" + order.getSymbol() + ":" + MessageUtils.CODE_SPREAD_IN_TRADING_VIEW;
                    if (redisService.containKey(keySpread)) {
                        spread = Double.parseDouble((String) redisService.getValue(keySpread));
                    }
                    currentPrice.set(bid + spread);
                }
                if (symbolCode.toUpperCase().equals(order.getSymbol())) {
                    order.updatePrice(currentPrice.get());
                }
            });
            Optional<Order> optionalOrder = this.queueMapPendingOrder.stream().parallel().filter(m -> m.getSymbol().equals(symbolCode)).findAny();
            if (optionalOrder.isPresent()) {
                List<Order> dupOrder = this.queueMapPendingOrder.stream().filter(m -> m.getActivationPrice().equals(currentPrice)).collect(Collectors.toList());
                if (!dupOrder.isEmpty()) {
                    logger.info("[QueueEntry] [updatePricePendingOrder] remove order in queueMapPendingOrder: " + dupOrder);

                    this.queueMapPendingOrder.removeAll(dupOrder);
                    putQueueMapPendingOrderToOpenOder(symbolCode, dupOrder);

                    //update database
                    List<Order> ordersUpdate = tradeService.updateTransactionTradeListOrder(dupOrder);
                    if (ordersUpdate.isEmpty()) {
                        logger.error("[QueueEntry] [updatePricePendingOrder] Xử lý lưu database bị lỗi");
                        this.queueMapPendingOrder.addAll(dupOrder);
                    }
//                    else {
//                        // Thread trả về hệ thống va luu len firebase
//                        ThreadSendOrderToClient threadSendOrderToClient = new ThreadSendOrderToClient(wsService, ordersUpdate, clientConnections, firebaseService, redisService, queueEntry);
//                        threadSendOrderToClient.start();
//                    }
                }

                logger.info("[QueueEntry] [updatePricePendingOrder] after update price in size order in queueMapPendingOrder: " + queueMapPendingOrder.size());
            }
        }
    }

    public void putQueueMapPendingOrderToOpenOder(String code, List<Order> order) {

        synchronized (this.queueMapOpenOder) {
            PriorityBlockingQueue<Order> priorityBlockingQueue = new PriorityBlockingQueue<>();
            if (this.queueMapOpenOder.containsKey(code)) {
                priorityBlockingQueue = this.queueMapOpenOder.get(code);
            }
            priorityBlockingQueue.addAll(order);

            this.queueMapOpenOder.put(code, priorityBlockingQueue);

            int countOrder = 0;

            for (String key : queueMapOpenOder.keySet()) {
                countOrder += queueMapOpenOder.get(key).size();
            }
            logger.info("[QueueEntry] [putQueueMapPendingOrderToOpenOder] after size order in queueMapOpenOder: " + countOrder);
        }
    }

    public void loadingDataToFire() throws ExecutionException, InterruptedException {
        //Khởi động lấy những lai data đang tồn tại trên redis vào queueMapOpenOder,queueMapPendingOrder
        tradeService.getOrderFromRedis();

        //Khởi động lấy data từ database vào queueMapVolumeTotal

        List<com.tcmarket.websocket.entity.VolumeTotal> volumeTotals = volumeTotalRepository.findAll();
        if (!volumeTotals.isEmpty()) {
            volumeTotals.parallelStream().forEach(volumeTotal -> {
                VolumeTotal volumeTotal1 = new VolumeTotal();
                volumeTotal1.setSymbol(volumeTotal.getSymbol());
                volumeTotal1.setVolume(volumeTotal.getVolume());
                volumeTotal1.setMargin(volumeTotal.getMargin());
                loadDingDataQueueMapVolumeTotal(String.valueOf(volumeTotal.getTransId()), volumeTotal1);
            });
            int countVolumeTotal = 0;
            for (String key : queueMapVolumeTotal.keySet()) {
                countVolumeTotal += queueMapVolumeTotal.get(key).size();
            }
            logger.info("[QueueEntry] [loadingDataToFire] size after queueMapVolumeTotal: " + countVolumeTotal);

        }
    }

    public void putQueueMapVolumeTotal(String transactionId, PriorityBlockingQueue<VolumeTotal> volumeTotals) {


        synchronized (this.queueMapVolumeTotal) {
            this.queueMapVolumeTotal.put(transactionId, volumeTotals);

            int countVolumeTotal = 0;
            for (String key : queueMapVolumeTotal.keySet()) {
                countVolumeTotal += queueMapVolumeTotal.get(key).size();
            }
            logger.info("[QueueEntry] [putQueueMapVolumeTotal] size after queueMapVolumeTotal: " + countVolumeTotal);
        }


    }

    public void loadDingDataQueueMapVolumeTotal(String transactionId, VolumeTotal volumeTotal) {


        synchronized (this.queueMapVolumeTotal) {
            PriorityBlockingQueue<VolumeTotal> priorityBlockingQueue = new PriorityBlockingQueue<>();
            if (this.queueMapVolumeTotal.containsKey(transactionId)) {
                priorityBlockingQueue = this.queueMapVolumeTotal.get(transactionId);
                priorityBlockingQueue.add(volumeTotal);
            } else {
                priorityBlockingQueue.add(volumeTotal);
            }
            this.queueMapVolumeTotal.put(transactionId, priorityBlockingQueue);

        }
    }

    public Boolean isCheckOrderExits(Order order) {
        synchronized (this.queueMapOpenOder) {
            PriorityBlockingQueue<Order> priorityBlockingQueue = this.queueMapOpenOder.get(order.getSymbol());
            if (Objects.isNull(priorityBlockingQueue)) {
                return false;
            }
            Order orders = priorityBlockingQueue.stream().filter(m -> m.getId().equals(order.getId())).findFirst().get();
            if (Objects.isNull(orders)) {
                return false;
            }
            return true;
        }
    }
}


