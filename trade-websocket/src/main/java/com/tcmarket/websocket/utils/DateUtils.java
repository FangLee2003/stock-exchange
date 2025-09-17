package com.tcmarket.websocket.utils;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtils {
    public static String convertTimestampToDate(Timestamp timestamp,String formatDate){
        SimpleDateFormat  format = new SimpleDateFormat(formatDate);
        return format.format(new Date(timestamp.getTime()));
    }

}
