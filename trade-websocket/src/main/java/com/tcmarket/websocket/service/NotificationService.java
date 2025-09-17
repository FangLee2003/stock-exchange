package com.tcmarket.websocket.service;

import com.tcmarket.websocket.dto.ResponseMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final SimpMessagingTemplate messagingTemplate;
    private final Logger LOG = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendGlobalNotification() {
        ResponseMessage message = new ResponseMessage("Global Notification");

        messagingTemplate.convertAndSend("/topic/global-notifications", message);
    }

    public void sendPrivateNotification(final String userId, String mess) {
//        LOG.info("userId: "+ userId);
        ResponseMessage message = new ResponseMessage(mess);

        messagingTemplate.convertAndSendToUser(userId,"/topic/private-notifications", message);
    }
}
