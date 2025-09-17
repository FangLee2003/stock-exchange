package com.tcmarket.websocket.service;

import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.TransactionTradeRequest;

import java.util.List;
import java.util.UUID;

public interface TradeService {
    Object addTransactionTrade(Order request);

    Object updateTransactionTrade(Order request);

    Object getResultTransactionTradeExists(String id);

    Object getResultIdAccountTransactionExists(UUID id);
    public List<Order> updateTransactionTradeListOrder(List<Order> orders);
    public Order computingMargin(Order order);

    void getOrderFromRedis();

}
