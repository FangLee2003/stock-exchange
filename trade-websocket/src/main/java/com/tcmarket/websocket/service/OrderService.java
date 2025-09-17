package com.tcmarket.websocket.service;

import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.ResponseMessage;

import java.security.Principal;

public interface OrderService {
    ResponseMessage getPrivateMessage(final Order order,
                                      final Principal principal);
    ResponseMessage getAuthentication(final Order order,
                                      final Principal principal);
}
