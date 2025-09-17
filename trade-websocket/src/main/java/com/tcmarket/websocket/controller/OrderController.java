package com.tcmarket.websocket.controller;

import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.ResponseMessage;
import com.tcmarket.websocket.service.OrderService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;


@Controller
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @MessageMapping("/private-message")
    @SendToUser("/topic/private-messages")
    public ResponseMessage getPrivateMessage(final Order order,
                                             final Principal principal)  {
        return orderService.getPrivateMessage(order,principal);
    }
    @MessageMapping("/authenticate")
    @SendToUser("/topic/authenticate")
    public ResponseMessage getAuthentication(final Order order,
                                             final Principal principal)  {
        return orderService.getAuthentication(order,principal);
    }
}
