package com.sentinelsec.backend.detector;

import com.sentinelsec.backend.model.LogEntry;
import com.sentinelsec.backend.model.SecuritySignal;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MaliciousPayloadDetector implements Detector {

    // Common SQL injection and malicious payload patterns
    private static final String[] SQLI_PATTERNS = {
            "OR '1'='1",
            "DROP TABLE",
            "SELECT * FROM",
            "UNION SELECT",
            "--"
    };

    @Override
    public List<SecuritySignal> detect(List<LogEntry> logs) {
        List<SecuritySignal> signals = new ArrayList<>();

        for (LogEntry entry : logs) {
            String event = entry.getEventType();
            if (event == null) continue;

            String eventUpper = event.toUpperCase();
            
            for (String pattern : SQLI_PATTERNS) {
                if (eventUpper.contains(pattern)) {
                    signals.add(new SecuritySignal(
                            entry.getIpAddress(),
                            "SQL_INJECTION_ATTEMPT",
                            "CRITICAL",
                            "Malicious payload detected matching pattern: " + pattern,
                            LocalDateTime.now()
                    ));
                    break; // No need to check other patterns for this entry
                }
            }
        }

        return signals;
    }
}
