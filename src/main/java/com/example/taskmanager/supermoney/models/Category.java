package com.example.taskmanager.supermoney.models;


public enum Category {
    BUGFIX,
    DOCUMENTATION,
    FEATURE,
    OTHER;

    public static Category from(String s) {
        if (s == null) return OTHER;
        try {
            return Category.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return OTHER;
        }
    }
}

