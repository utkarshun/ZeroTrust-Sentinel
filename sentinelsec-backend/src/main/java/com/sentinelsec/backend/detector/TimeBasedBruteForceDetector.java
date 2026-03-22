package com.sentinelsec.backend.detector;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeBasedBruteForceDetector implements com.sentinelsec.backend.detector.Detector {

    private static final int THRESHOLD = 5;
    private static final int TIME_WINDOW_SECONDS = 120;

    @Override
    public List<com.sentinelsec.backend.model.SecuritySignal> detect(List<com.sentinelsec.backend.model.LogEntry> entries) {
        List<com.sentinelsec.backend.model.SecuritySignal> signals = new ArrayList<>();
        Map<String, List<LocalDateTime>> failedLogins = new HashMap<>();

        for (com.sentinelsec.backend.model.LogEntry entry : entries) {
            if ("LOGIN_FAILED".equals(extractValue(entry, "eventType"))) {
                String ip = extractValue(entry, "ipAddress");
                LocalDateTime time = LocalDateTime.parse(extractValue(entry, "timestamp"));
                failedLogins.putIfAbsent(ip, new ArrayList<>());
                failedLogins.get(ip).add(time);
            }
        }

        for (Map.Entry<String, List<LocalDateTime>> record : failedLogins.entrySet()) {
            String ip = record.getKey();
            List<LocalDateTime> times = record.getValue();
            Collections.sort(times);

            for (int i = 0; i <= times.size() - THRESHOLD; i++) {
                LocalDateTime start = times.get(i);
                LocalDateTime end = times.get(i + THRESHOLD - 1);
                long seconds = Duration.between(start, end).getSeconds();

                if (seconds <= TIME_WINDOW_SECONDS) {
                    signals.add(new com.sentinelsec.backend.model.SecuritySignal(
                            ip,
                            "TIME_BASED_BRUTE_FORCE",
                            "CRITICAL",
                            "Rapid brute force detected (" + THRESHOLD + " attempts in " + seconds + " seconds)",
                            LocalDateTime.now()
                    ));
                    break;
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