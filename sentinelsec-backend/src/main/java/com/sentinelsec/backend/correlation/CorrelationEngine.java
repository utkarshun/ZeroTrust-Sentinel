package com.sentinelsec.backend.correlation;

import com.sentinelsec.backend.model.CorrelatedThreat;
import com.sentinelsec.backend.model.SecuritySignal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CorrelationEngine {
    private final RiskScoreCalculator calculator = new RiskScoreCalculator();

    public List<CorrelatedThreat> correlate(List<SecuritySignal> signals) {
        Map<String, List<SecuritySignal>> groupedByIP = new HashMap<>();

        for (SecuritySignal signal : signals) {
            groupedByIP
                    .computeIfAbsent(signal.getIpAddress(), k -> new ArrayList<>())
                    .add(signal);
        }
        List<CorrelatedThreat> threats = new ArrayList<>();

        for (Map.Entry<String, List<SecuritySignal>> entry : groupedByIP.entrySet()) {
            String ip = entry.getKey();
            List<SecuritySignal> ipSignals = entry.getValue();
            int score = calculator.calculateScore(ipSignals);
            String level = calculator.getRiskLevel(score);
            if (!level.equals("LOW")) {
                threats.add(new CorrelatedThreat(ip, ipSignals, score, level));
            }
        }
        return threats;
    }
}