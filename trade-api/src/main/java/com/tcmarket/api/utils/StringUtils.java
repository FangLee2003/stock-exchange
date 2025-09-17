package com.tcmarket.api.utils;

import java.util.Random;

public class StringUtils {
    public static String getRandomTransactionName(){
        Random rand = new Random();
        int min=100000;
        int max=999999;
        return String.valueOf(rand.nextInt(max - min + 1) + min);
    }

}
