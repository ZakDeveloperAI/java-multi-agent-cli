package com.zak.multiagent.util;

public final class Sanitizer {

    private Sanitizer() {
    }

    public static String clean(String input, int maxLength) {
        if (input == null) {
            return "";
        }
        String s = input.replaceAll("[\\p{Cntrl}&&[^\n\t]]", "");
        s = s.strip();
        if (s.length() > maxLength) {
            s = s.substring(0, maxLength);
        }
        return s;
    }

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
