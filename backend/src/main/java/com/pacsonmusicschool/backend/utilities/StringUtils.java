package com.pacsonmusicschool.backend.utilities;

public class StringUtils {

    private StringUtils() {}

    public static String capitalize(String str) {
        if (str == null || str.isBlank()) return str;
        return Character.toUpperCase(str.charAt(0)) + str.substring(1).toLowerCase();
    }

}
