package com.tcmarket.websocket.utils;

import com.tcmarket.websocket.dto.Order;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.stream.Collectors;


public class QueueUtils {
    public static Double getTotalProfit(String transId, Map<String, PriorityBlockingQueue<Order>> queueMap) {
        long startTime = System.nanoTime();
        List<Order> orders = new ArrayList<>();
        Double totalProfit = 0d;
        for (String key : queueMap.keySet()
        ) {
            PriorityBlockingQueue<Order> priorityBlockingQueue = queueMap.get(key);
            DoubleSummaryStatistics statistics = priorityBlockingQueue.stream().filter(order -> order.getTransId().equals(transId)).mapToDouble((o)->o.getProfit()).summaryStatistics();
            totalProfit += statistics.getCount();
            orders.addAll(priorityBlockingQueue.stream().filter(order -> order.getTransId().equals(transId)).collect(Collectors.toList()));
        }
        long endTime = System.nanoTime();
        long totalTime = (endTime - startTime) / 1000000L;
        System.out.println("Lay list getOrder: " + totalTime + " ms");
        System.out.println("totalProfit: " + totalProfit);
        return totalProfit;
    }
}
