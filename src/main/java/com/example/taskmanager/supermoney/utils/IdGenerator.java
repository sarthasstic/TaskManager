package com.example.taskmanager.supermoney.utils;


import java.util.UUID;

public class IdGenerator {
    public static String generate(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}

