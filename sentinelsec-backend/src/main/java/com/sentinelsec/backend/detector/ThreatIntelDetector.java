package com.sentinelsec.backend.detector;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ThreatIntelDetector implements com.sentinelsec.backend.detector.Detector {

    private final Set<String> maliciousIPs = new HashSet<>();

    public ThreatIntelDetector() {
        loadThreatIntel();
    }

    private void loadThreatIntel() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        getClass().getClassLoader().getResourceAsStream("threat_intel.txt")
                )
        )) {

            String line;
            while ((line = reader.readLine()) != null) {
                maliciousIPs.add(line.trim());
            }

        } catch (Exception e) {
            System.out.println("Error loading threat intelligence file");
            e.printStackTrace();
        }
    }

    @Override
    public List<com.sentinelsec.backend.model.SecuritySignal> detect(List<com.sentinelsec.backend.model.LogEntry> entries) {
        List<com.sentinelsec.backend.model.SecuritySignal> signals = new ArrayList<>();
        Set<String> flaggedIPs = new HashSet<>();

        for (com.sentinelsec.backend.model.LogEntry entry : entries) {
            String ip = entry.getIpAddress();
            if (maliciousIPs.contains(ip) && !flaggedIPs.contains(ip)) {
                flaggedIPs.add(ip);

                signals.add(new com.sentinelsec.backend.model.SecuritySignal(
                        ip,
                        "THREAT_INTEL_MATCH",
                        "CRITICAL",
                        "IP found in threat intelligence blacklist",
                        LocalDateTime.now()
                ));
            }
        }

        return signals;
    }
}