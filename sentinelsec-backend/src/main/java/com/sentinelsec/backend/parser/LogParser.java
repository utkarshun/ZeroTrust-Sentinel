package com.sentinelsec.backend.parser;

import com.sentinelsec.backend.model.LogEntry;

public class LogParser {
    public LogEntry parseLine(String line) {
        try {
            String[] parts = line.split(" ");
            String timestamp = parts[0];
            String eventType = parts[1];
            String ipAddress = parts[2];

            return new LogEntry(timestamp, eventType, ipAddress);
        } catch (Exception e) {
            System.out.println("Error parsing log line : " + line);
            return null;
        }
    }
}
