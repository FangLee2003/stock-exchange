package com.tcmarket.websocket.component;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tcmarket.websocket.config.QueueEntry;

import com.tcmarket.websocket.dto.Message;
import net.bytebuddy.description.method.MethodDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by detv on 16/10/2023
 */
@Component
public class WebSocketEventListener {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);

    @Autowired
    private QueueEntry queueEntry;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        logger.info("Received a new web socket connection");
        logger.info("User with Id: " + event.getUser());
        logger.info("simpConnectMessage: "+ event.getMessage().getHeaders().get("simpConnectMessage").toString());
        // Define the regex pattern to match the transId value
        Pattern pattern = Pattern.compile("transId=\\[([^\\]]+)]");

        // Create a Matcher object
        Matcher matcher = pattern.matcher(event.getMessage().getHeaders().get("simpConnectMessage").toString());

        // Find the transId value
        if (matcher.find()) {
            String transId = matcher.group(1);
            logger.trace("TransId: " + transId);
            this.queueEntry.putClientConnections(transId,event.getUser().toString());
        } else {
            logger.warn("TransId not found in the input string");
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        logger.info("handleWebSocketDisconnectListener: " + event.getUser().getName());
        this.queueEntry.popClientConnections(event.getUser().getName());
    }

}
