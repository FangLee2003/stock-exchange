package com.tcmarket.websocket.trade;

import com.tcmarket.websocket.component.ThreadOrderToRedis;
import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.controller.MessageController;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.enums.TransactionTradeSideEnum;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.TradeService;
import com.tcmarket.websocket.service.imp.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//@Component
public class OrderHandler extends Thread {
    private final Logger LOG = LoggerFactory.getLogger(MessageController.class);
    private final QueueEntry queueEntry;
    private final Order order;
    private final TradeService tradeService;

    private final FirebaseService firebaseService;

    private final RedisService redisService;

    public OrderHandler(QueueEntry queueEntry, Order order, TradeService tradeService, FirebaseService firebaseService, RedisService redisService) {
        this.queueEntry = queueEntry;
        this.order = order;
        this.tradeService = tradeService;
        this.firebaseService = firebaseService;
        this.redisService = redisService;
    }

    public void run() {

        LOG.info("[OrderHandler] [run] saveToQueueEntry!!");

        if (TransactionTradeSideEnum.BUY.getSide().equals(order.getSide().toUpperCase()) || TransactionTradeSideEnum.SELL.getSide().equals(order.getSide().toUpperCase())) {
            if(TransactionTradeSideEnum.EDIT.getSide().equals(order.getSideBefore().toUpperCase()) ){
                queueEntry.removeQueueMapOpenOder(order.getSymbol(), order);
            }
            queueEntry.putQueueMapOpenOder(order.getSymbol(), order); // type = OPEN_ORDER ( side = BUY, SELL)
        }
        if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(order.getSide().toUpperCase()) || TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(order.getSide().toUpperCase())) {
            if(TransactionTradeSideEnum.EDIT.getSide().equals(order.getSideBefore().toUpperCase()) ){
                queueEntry.removeQueueMapPendingOder(order);
            }
            queueEntry.putQueueMapPendingOrder(order); // type = PENDING_ORDER // ( side = BUY_LIMIT, SELL_LIMIT)
        }
        if (TransactionTradeSideEnum.CANCEL.getSide().equals(order.getSide().toUpperCase())) {
            if (TransactionTradeSideEnum.BUY.getSide().equals(order.getSideBefore().toUpperCase()) || TransactionTradeSideEnum.SELL.getSide().equals(order.getSideBefore().toUpperCase())) {
                queueEntry.removeQueueMapOpenOder(order.getSymbol(), order); // type = OPEN_ORDER ( side = BUY, SELL)
            }
            if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(order.getSideBefore().toUpperCase()) || TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(order.getSideBefore().toUpperCase())) {
                queueEntry.removeQueueMapPendingOder(order); // type = PENDING_ORDER // ( side = BUY_LIMIT, SELL_LIMIT)
            }
        }
//        LOG.info("[OrderHandler] [run] saveToFirebase!!");
//        try {
//            firebaseService.createOrder(order);
//        } catch (InterruptedException e) {
//            LOG.info("[OrderHandler] [run] InterruptedException firebase: " + e.getMessage());
//
//        } catch (ExecutionException e) {
//            LOG.info("[OrderHandler] [run] ExecutionException firebase: " + e.getMessage());
//        }
        LOG.info("[OrderHandler] [run] saveToRedis!!");
        ThreadOrderToRedis threadOrderToRedis = new ThreadOrderToRedis(order,redisService);
        threadOrderToRedis.start();
        // Giải phóng bộ nhớ
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
