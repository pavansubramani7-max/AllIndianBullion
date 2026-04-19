package com.aib.allindianbullion.data.model;

import java.util.HashMap;
import java.util.Map;

public class Enquiry {
    public String name, phone, email, city, enquiryType, message;
    public long createdAt;

    public Enquiry(String name, String phone, String email, String city,
                   String enquiryType, String message) {
        this.name = name; this.phone = phone; this.email = email;
        this.city = city; this.enquiryType = enquiryType;
        this.message = message;
        this.createdAt = System.currentTimeMillis();
    }

    public Map<String, Object> toFirestore() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("phone", phone);
        map.put("email", email);
        map.put("city", city);
        map.put("enquiryType", enquiryType);
        map.put("message", message);
        map.put("createdAt", createdAt);
        map.put("status", "pending");
        map.put("source", "android_app");
        return map;
    }
}
