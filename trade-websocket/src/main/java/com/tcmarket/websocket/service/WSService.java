package com.tcmarket.websocket.service;

import com.tcmarket.websocket.dto.ResponseMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WSService {
    private final Logger LOG = LoggerFactory.getLogger(WSService.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    private final RedisTemplate template;

    @Autowired
    public WSService(SimpMessagingTemplate messagingTemplate, NotificationService notificationService, RedisTemplate template) {
        this.messagingTemplate = messagingTemplate;
        this.notificationService = notificationService;
        this.template = template;
    }

    public void notifyFrontend(final String message) {
        ResponseMessage response = new ResponseMessage(message);
        notificationService.sendGlobalNotification();

        messagingTemplate.convertAndSend("/topic/messages", response);
    }

    public void notifyUser(final String id, final String message) {
        LOG.info("id: " + id + " message: " + message);
        ResponseMessage response = new ResponseMessage(message);

        notificationService.sendPrivateNotification(id,message);
        messagingTemplate.convertAndSendToUser(id, "/topic/private-messages", response);
    }
    public void notifyUserPrivate(final String id, final String message) {
        LOG.info("id: " + id + " message: " + message);
        ResponseMessage response = new ResponseMessage(message);
        notificationService.sendPrivateNotification(id,message);
        messagingTemplate.convertAndSendToUser(id, "/topic/private-messages/", response);
    }

    public void notifyPriceMarket(final String message) {
        ResponseMessage response = new ResponseMessage(message);
       // notificationService.sendGlobalNotification();

        messagingTemplate.convertAndSend("/topic/messages", response);
    }


}
