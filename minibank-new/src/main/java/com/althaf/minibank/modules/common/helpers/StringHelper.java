package com.althaf.minibank.modules.common.helpers;

import java.util.regex.Pattern;

public final class StringHelper {
    private static final Pattern WORD_BOUNDARY = Pattern.compile("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])");

    public static boolean isNullOrWhitespace(String str) {
        if (str == null) {
            return true;
        }

        for (int i = 0; i < str.length(); i++) {
            if (!Character.isWhitespace(str.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    public static boolean ensurePinIsDigit(String pin) {
        for (int i = 0; i < pin.length(); i++) {
            if (!Character.isDigit(pin.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    // public static boolean ensurePinTidakBerulang(String pin) {
    //     ensurePinIsDigit(pin);

    //     ArrayList<String> allpin = new ArrayList<>(); // 1 2 3 4 5 6

    //     for (int i = 0; i < allpin.size(); i++) {
    //         String x = allpin.get(i);
            
    //         if (x == (i+1))
    //         // if (i == 0 ) {
    //         //     boolean y = x != null 
    //         //         ? (Character.toString(i)) 
    //         //         : false;
    //         // }
    //     }

    //     return true;
    // }

    public static String toWords(String value) { 
        if (value == null || value.isEmpty()) { 
            return ""; 
        } 
        
        return WORD_BOUNDARY 
            .matcher(value) 
            .replaceAll(" ") 
            .toLowerCase(); 
    }
}
