package com.sentinelsec.backend.correlation;

import com.sentinelsec.backend.model.SecuritySignal;

import java.util.List;

public class RiskScoreCalculator {
    public int calculateScore(List<SecuritySignal> signals) {
        int score = 0;
        for (SecuritySignal signal : signals) {
            switch (signal.getSeverity()) {
                case "CRITICAL":
                    score += 50;
                    break;
                case "HIGH":
                    score += 30;
                    break;
                case "MEDIUM":
                    score += 15;
                    break;
                case "LOW":
                    score += 5;
                    break;
                default:
                    break;
            }
        }
        return score;
    }

    public String getRiskLevel(int score) {
        if (score >= 80) {
            return "CRITICAL";
        }
        if (score >= 50) {
            return "HIGH";
        }
        if (score >= 25) {
            return "MEDIUM";
        }
        return "LOW";
    }
}
