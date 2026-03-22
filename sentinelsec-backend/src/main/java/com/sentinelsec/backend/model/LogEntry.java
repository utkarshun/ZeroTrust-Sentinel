package com.sentinelsec.backend.model;

public class LogEntry {

    private String timestamp;
    private String eventType;
    private String ipAddress;

    public LogEntry() {
    }

    public LogEntry(String timestamp, String eventType, String ipAddress) {
        this.timestamp = timestamp;
        this.eventType = eventType;
        this.ipAddress = ipAddress;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Override
    public String toString() {
        return "LogEntry{" +
                "timestamp='" + timestamp + '\'' +
                ", eventType='" + eventType + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                '}';
    }
}