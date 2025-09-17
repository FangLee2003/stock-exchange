package com.tcmarket.websocket.controller;

import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.dto.Message;
import com.tcmarket.websocket.dto.ResponseMessage;
import com.tcmarket.websocket.service.NotificationService;
import com.tcmarket.websocket.trade.OrderHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

import java.security.Principal;

@Controller
public class MessageController {
    private final Logger LOG = LoggerFactory.getLogger(MessageController.class);
    @Autowired
    private NotificationService notificationService;
    private final QueueEntry queueEntry;

    @Autowired
    private RedisTemplate template;

    public MessageController(QueueEntry queueEntry) {
        this.queueEntry = queueEntry;
    }



    @MessageMapping("/message")
    @SendTo("/topic/messages")
    public ResponseMessage getMessage(final Message message) throws InterruptedException {
        Thread.sleep(1000);
        notificationService.sendGlobalNotification();
        return new ResponseMessage(HtmlUtils.htmlEscape(message.getMessageContent()));
    }

//    @MessageMapping("/private-message")
//    @SendToUser("/topic/private-messages")
//    public ResponseMessage getPrivateMessage(final Message message,
//                                             final Principal principal) throws InterruptedException {
//        Thread.sleep(1000);
//        LOG.info("principal: " + principal.getName());
//
//        queueEntry.putClientConnections(message.getTransactionId(),principal.getName());
//        OrderHandler orderHandler = new OrderHandler();
//        orderHandler.start();
//
//        notificationService.sendPrivateNotification(principal.getName());
//        return new ResponseMessage(HtmlUtils.htmlEscape(
//                "Sending private message to user " + principal.getName() + ": "
//                        + message.getMessageContent())
//        );
//    }


}
