package com.sentinelsec.backend.detector;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuspiciousIPDetector implements com.sentinelsec.backend.detector.Detector {

    @Override
    public List<com.sentinelsec.backend.model.SecuritySignal> detect(List<com.sentinelsec.backend.model.LogEntry> logs) {
        List<com.sentinelsec.backend.model.SecuritySignal> signals = new ArrayList<>();
        Set<String> flaggedIPs = new HashSet<>();

        for (com.sentinelsec.backend.model.LogEntry log : logs) {
            String ip = extractValue(log, "ipAddress");

            if (ip.startsWith("192.168") && !flaggedIPs.contains(ip)) {
                flaggedIPs.add(ip);
                signals.add(new com.sentinelsec.backend.model.SecuritySignal(
                        ip,
                        "SUSPICIOUS_IP",
                        "MEDIUM",
                        "IP belongs to suspicious private range",
                        LocalDateTime.now()
                ));
            }
        }

        return signals;
    }

    private String extractValue(com.sentinelsec.backend.model.LogEntry entry, String key) {
        String text = String.valueOf(entry);
        String marker = key + "='";
        int start = text.indexOf(marker);
        if (start < 0) {
            return "";
        }
        start += marker.length();
        int end = text.indexOf('\'', start);
        if (end < 0) {
            return "";
        }
        return text.substring(start, end);
    }
}