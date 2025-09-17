package com.tcmarket.websocket.service.imp;

import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.ResponseMessage;
import com.tcmarket.websocket.dto.ResponseMessageNotification;
import com.tcmarket.websocket.enums.ResponseMessageEnum;
import com.tcmarket.websocket.enums.TransactionTradeSideEnum;
import com.tcmarket.websocket.service.NotificationService;
import com.tcmarket.websocket.service.OrderService;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.TradeService;
import com.tcmarket.websocket.trade.OrderHandler;
import com.tcmarket.websocket.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.security.Principal;
import java.util.Objects;

@Service
public class OrderServiceImp implements OrderService {
    private final Logger LOG = LoggerFactory.getLogger(OrderServiceImp.class);

    private final NotificationService notificationService;
    private final QueueEntry queueEntry;
    private final TradeService tradeService;
    private final RedisService redisService;

    private final FirebaseService firebaseService;




    public OrderServiceImp(NotificationService notificationService, QueueEntry queueEntry, TradeService tradeService, RedisService redisService, FirebaseService firebaseService) {
        this.notificationService = notificationService;
        this.queueEntry = queueEntry;
        this.tradeService = tradeService;
        this.redisService = redisService;
        this.firebaseService = firebaseService;
    }

    @Override
    public ResponseMessage getPrivateMessage( Order order, Principal principal) {
        LOG.info("[INFO][OrderServiceImp] [getPrivateMessage]  principal: " + principal.getName() + " order: " + order.toString());
        Long startTime = System.currentTimeMillis();
        //Check transId có tồn tài không??
//        if (tradeService.getResultIdAccountTransactionExists(UUID.fromString(order.getTransId()) ) == "00") {
//            LOG.error("[OrderServiceImp] [getPrivateMessage] Không tồn tại tài khoản giao dịch: " + order.getTransId());
//            notificationService.sendPrivateNotification(principal.getName(),MessageUtils.MESSAGE_EN_INTERNAL_ERROR_SERVER);
//            return new ResponseMessage(HtmlUtils.htmlEscape(MessageUtils.MESSAGE_EN_INTERNAL_ERROR_SERVER));
//        }
        // Luu vao queue connections
      //  queueEntry.putClientConnections(order.getTransId(), principal.getName());

        if (order.getId().isEmpty() || order.getId().length() == 0) {
            if(TransactionTradeSideEnum.BUY.getSide().equals(order.getSide().toUpperCase())  || TransactionTradeSideEnum.SELL.getSide().equals(order.getSide().toUpperCase())){
                Order orderMargin = tradeService.computingMargin(order);
                if(Objects.isNull(orderMargin)){
                    ResponseMessageNotification responseMessage = new ResponseMessageNotification(ResponseMessageEnum.ERROR.getType(),ResponseMessageEnum.ERROR.getType(),MessageUtils.CONTENT_ERROR_RESPONSE_MESSAGE);
                    notificationService.sendPrivateNotification(principal.getName(),responseMessage.toString());
                    return new ResponseMessage(HtmlUtils.htmlEscape(
                            MessageUtils.NO_ENOUGH)
                    );
                }
               order  = orderMargin;
            }

            LOG.info("[OrderController] [getPrivateMessage]  principal: " + principal.getName() + " order after margin " + order.toString());
            LOG.info("[OrderServiceImp] [getPrivateMessage] saveToDatabase!!");
            String id = StringUtils.genID(MessageUtils.CODE_TRANSACTION);
            order.setId(id);
            //Check id co ton tai trong bang transaction Trade;
            if (tradeService.getResultTransactionTradeExists(id) == "01") {
                LOG.error("[OrderServiceImp] [getPrivateMessage] Trùng id: " + id);
                notificationService.sendPrivateNotification(principal.getName(),MessageUtils.MESSAGE_EN_INTERNAL_ERROR_SERVER);
                return new ResponseMessage(HtmlUtils.htmlEscape(MessageUtils.MESSAGE_EN_INTERNAL_ERROR_SERVER));
            }
            tradeService.addTransactionTrade(order);
        } else {
            LOG.info("[OrderServiceImp] [getPrivateMessage] updateToDatabase!!");
            tradeService.updateTransactionTrade(order);
        }

        OrderHandler orderHandler = new OrderHandler(queueEntry, order, tradeService, firebaseService, redisService);
        orderHandler.start();

        LOG.info("[OrderServiceImp] [getPrivateMessage] order: " + order);
        PushNotificationToClient pushNotificationToClient = new PushNotificationToClient(order,notificationService,principal);
        pushNotificationToClient.start();

        LOG.info("[OrderServiceImp] [getPrivateMessage] time processing: " + (System.currentTimeMillis() - startTime) + " ms");
        return new ResponseMessage(HtmlUtils.htmlEscape(
                        order.toString())
        );
    }

    @Override
    public ResponseMessage getAuthentication(Order order, Principal principal) {
        return null;
    }

    public class PushNotificationToClient extends Thread {
        private final  Order order;
        private final NotificationService notificationService;
        private final Principal principal;

        public PushNotificationToClient(Order order, NotificationService notificationService,Principal principal) {
            this.order = order;
            this.notificationService = notificationService;
            this.principal = principal;
        }

        @Override
        public void run() {
            ResponseMessageNotification responseMessage = new ResponseMessageNotification();
            responseMessage.setType(ResponseMessageEnum.SUCCESS.getType());
            if((TransactionTradeSideEnum.BUY.getSide().equals(order.getSide().toUpperCase())  || TransactionTradeSideEnum.SELL.getSide().equals(order.getSide().toUpperCase())) && order.getSideBefore() == ""){
                responseMessage.setMessage(MessageUtils.MESSAGE_SUCCESS_RESPONSE_MESSAGE_BUY_AND_SELL);
                responseMessage.setContent(String.format(MessageUtils.CONTENT_SUCCESS_RESPONSE_MESSAGE,order.getSide(),order.getVolume(),order.getSymbol().split(":")[1],order.getOpenPrice().toString()));
            } else if((TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(order.getSide().toUpperCase())  || TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(order.getSide().toUpperCase())) && order.getSideBefore() == ""){
                responseMessage.setMessage(MessageUtils.MESSAGE_SUCCESS_RESPONSE_MESSAGE_BUY_LIMIT_AND_SELL_LIMIT);
                responseMessage.setContent(String.format(MessageUtils.CONTENT_SUCCESS_RESPONSE_MESSAGE,order.getSide(),order.getVolume(),order.getSymbol().split(":")[1],order.getOpenPrice().toString()));
            } else if(TransactionTradeSideEnum.CANCEL.getSide().equals(order.getSide().toUpperCase()) && (TransactionTradeSideEnum.BUY.getSide().equals(order.getSideBefore().toUpperCase())  || TransactionTradeSideEnum.SELL.getSide().equals(order.getSideBefore().toUpperCase())) ){
                responseMessage.setMessage(MessageUtils.MESSAGE_CANCEL_RESPONSE_MESSAGE_BUY_AND_SELL);
                responseMessage.setContent(String.format(MessageUtils.CONTENT_SUCCESS_RESPONSE_MESSAGE,order.getSide(),order.getVolume(),order.getSymbol().split(":")[1],order.getOpenPrice().toString()));
            }else if(TransactionTradeSideEnum.CANCEL.getSide().equals(order.getSide().toUpperCase()) && (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(order.getSideBefore().toUpperCase())  || TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(order.getSideBefore().toUpperCase())) ){
                responseMessage.setMessage(MessageUtils.MESSAGE_CANCEL_RESPONSE_MESSAGE_BUY_LIMIT_AND_SELL_LIMIT);
                responseMessage.setContent(String.format(MessageUtils.CONTENT_SUCCESS_RESPONSE_MESSAGE,order.getSide(),order.getVolume(),order.getSymbol().split(":")[1],order.getOpenPrice().toString()));
            } else {
                responseMessage.setMessage(MessageUtils.MESSAGE_SUCCESS_RESPONSE_MESSAGE_EDIT);
                responseMessage.setContent(String.format(MessageUtils.CONTENT_SUCCESS_RESPONSE_MESSAGE,order.getSide(),order.getVolume(),order.getSymbol().split(":")[1],order.getOpenPrice().toString()));
            }
            notificationService.sendPrivateNotification(principal.getName(),responseMessage.toString());
        }
    }
}
