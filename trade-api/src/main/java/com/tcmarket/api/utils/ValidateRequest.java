package com.tcmarket.api.utils;

import java.util.regex.Pattern;

public class ValidateRequest {
//   private static String EMAIL_PATTERN = "^[a-zA-Z][\\w-]+@([\\w]+\\.[\\w]+|[\\w]+\\.[\\w]{2,}\\.[\\w]{2,})$";
   private static String EMAIL_PATTERN = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";
    private static String NUMBER_PATTERN = "^\\d+$";

    private static String UUID_PATTERN = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

        public static Boolean validateEmail(String email) {
       if(Pattern.matches(EMAIL_PATTERN, email)){
           return true;
       }else {
           return false;
       }

    }
    public static Boolean isNotEmpty(String path){
        return !path.isEmpty();
    }
    public static Boolean validatePhone(String phone) {
        if(!Pattern.matches(NUMBER_PATTERN, phone)){
            return true;
        }else {
            return false;
        }
    }
    public static Boolean validateAccountNumber(String number) {
        if(!Pattern.matches(NUMBER_PATTERN, number)){
            return true;
        }else {
            return false;
        }
    }
    public static Boolean validateInitialDeposit(String number) {
        if(!Pattern.matches(NUMBER_PATTERN, number)){
            return true;
        }else {
            return false;
        }
    }

    public static boolean validateUUID(String leverageId) {
        if(!Pattern.matches(UUID_PATTERN, leverageId)){
            return true;
        }else {
            return false;
        }
    }
}

