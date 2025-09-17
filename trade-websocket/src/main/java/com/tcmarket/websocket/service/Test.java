package com.tcmarket.websocket.service;

import com.google.gson.Gson;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.service.imp.RedisServiceImp;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class Test {
    //Comparator for name field

    public final static int THREAD_POOL_SIZE = 10;
    public final static int COUNT_RECORD = 10000;
    public static final Map<String, PriorityBlockingQueue<Order>> queueMap = new ConcurrentHashMap<String, PriorityBlockingQueue<Order>>();
    public final static String[] listCode = new String[]{"AUDCAD", "AUDCHF", "VFS", "AUDUSD"};
    private final static Integer length = listCode.length;

    public static void main(String[] args) {
        Object jsonTotalProfit = "TotalBalance{balance=10000.0, credit=0.0, equity=10002.0, freeFunds=6696.0, margin=3306.0, marginLevel=302.540834845735, profit=2.0}";
        TotalBalance totalBalance = new Gson().fromJson(jsonTotalProfit.toString().replace(MessageUtils.TOTAL_BALANCE,""), TotalBalance.class);
        System.out.println(totalBalance.getBalance());
    }

}
