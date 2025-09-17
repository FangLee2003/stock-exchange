package com.tcmarket.api.utils;

import com.google.gson.Gson;

import java.util.List;

public class GsonUtils {
   public static Gson gson = new Gson();
    public static String toJson(Object jsonObject) {
        return gson.toJson(jsonObject);
    }
    public static <T> T fromJson(String jsonObject, Class<T> type) {
        return gson.fromJson(jsonObject, type);
    }

}
