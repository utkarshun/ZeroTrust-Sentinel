package com.sentinelsec.backend.detector;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BruteForceDetector implements com.sentinelsec.backend.detector.Detector {

    private static final int THRESHOLD = 5;

    @Override
    public List<com.sentinelsec.backend.model.SecuritySignal> detect(List<com.sentinelsec.backend.model.LogEntry> entries) {
        Map<String, Integer> failedAttempts = new HashMap<>();
        List<com.sentinelsec.backend.model.SecuritySignal> signals = new ArrayList<>();

        for (com.sentinelsec.backend.model.LogEntry entry : entries) {
            if ("LOGIN_FAILED".equals(extractValue(entry, "eventType"))) {

                String ip = extractValue(entry, "ipAddress");
                failedAttempts.put(ip, failedAttempts.getOrDefault(ip, 0) + 1);

                if (failedAttempts.get(ip) == THRESHOLD) {
                    signals.add(new com.sentinelsec.backend.model.SecuritySignal(
                            ip,
                            "BRUTE_FORCE",
                            "HIGH",
                            "Multiple failed login attempts detected",
                            LocalDateTime.now()
                    ));
                }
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