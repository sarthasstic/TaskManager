package com.example.taskmanager.supermoney.utils;


import java.util.ArrayList;
import java.util.List;

/**
 * Very small parser to split CLI command tokens.
 * Commands are space-separated. Titles may not contain spaces in sample input;
 * if needed, this can be extended to support quoted strings.
 */
public class CommandParser {

    /**
     * Splits raw line into tokens by whitespace.
     * Simple implementation (no quoted strings handling).
     */
    public static List<String> parse(String line) {
        List<String> tokens = new ArrayList<>();
        if (line == null) return tokens;
        String[] parts = line.trim().split("\\s+");
        for (String p : parts) {
            if (!p.isEmpty()) tokens.add(p);
        }
        return tokens;
    }
}
