package com.tcmarket.websocket.utils;

import java.util.Random;

public class StringUtils {
    public static String genID(String key) {
        return key + new Random().nextInt(1000000)+ String.valueOf(System.nanoTime());
    }

}
