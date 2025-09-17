package com.tcmarket.websocket.utils;

import java.util.Random;

public class TimeUtils {
    private static final String TCMARKET_CODE = "TC";

    public static String randomTradeCode() {
        Random rand = new Random();
        return TCMARKET_CODE + rand.nextInt(1000000000) + String.valueOf(System.currentTimeMillis());
    }
}
