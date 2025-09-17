package com.tcmarket.api.utils;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class DateUtils {
    public static String convertTimestampToDate(Timestamp timestamp,String formatDate){
        SimpleDateFormat  format = new SimpleDateFormat(formatDate);
        return format.format(new Date(timestamp.getTime()));
    }
    public static Timestamp convertStringToTimestamp(String date,String formatDate) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat(formatDate);
        Date parsedDate = dateFormat.parse(date);
        Timestamp timestamp = new java.sql.Timestamp(parsedDate.getTime());
        return timestamp;
    }

}
