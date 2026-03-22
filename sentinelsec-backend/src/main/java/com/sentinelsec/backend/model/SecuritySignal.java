package com.sentinelsec.backend.model;

import java.time.LocalDateTime;

public class SecuritySignal {
    private final String ipAddress;
    private final String signalType;
    private final String severity;
    private final String description;
    private final LocalDateTime timestamp;

    public SecuritySignal(String ipAddress, String signalType, String severity, String description, LocalDateTime timestamp) {
        this.ipAddress = ipAddress;
        this.signalType = signalType;
        this.severity = severity;
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getSignalType() {
        return signalType;
    }

    public String getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + severity + "]" + signalType +
                " | IP: " + ipAddress +
                " | Time: " + timestamp +
                " | " + description;
    }
}
