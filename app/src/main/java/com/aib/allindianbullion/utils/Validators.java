package com.aib.allindianbullion.utils;

import android.text.TextUtils;
import java.util.regex.Pattern;

public class Validators {

    public static String validateName(String v) {
        if (TextUtils.isEmpty(v) || v.trim().length() < 2)
            return "Name must be at least 2 characters";
        return null;
    }

    public static String validatePhone(String v) {
        if (TextUtils.isEmpty(v)) return "Phone number is required";
        String digits = v.trim().replaceAll("\\D", "");
        if (digits.length() != 10) return "Enter a valid 10-digit phone number";
        if (!digits.matches("[6-9]\\d{9}")) return "Phone must start with 6, 7, 8, or 9";
        return null;
    }

    public static String validateEmail(String v) {
        if (TextUtils.isEmpty(v)) return "Email is required";
        if (!Pattern.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$", v.trim()))
            return "Enter a valid email address";
        return null;
    }

    public static String validateMessage(String v) {
        if (TextUtils.isEmpty(v) || v.trim().length() < 10)
            return "Message must be at least 10 characters";
        return null;
    }

    public static String validateRequired(String v, String field) {
        if (TextUtils.isEmpty(v) || v.trim().isEmpty())
            return field + " is required";
        return null;
    }
}
