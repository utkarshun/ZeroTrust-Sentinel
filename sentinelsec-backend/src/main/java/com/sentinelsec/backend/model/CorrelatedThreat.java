package com.sentinelsec.backend.model;

import java.util.List;

public class CorrelatedThreat {
    private String ipAddress;
    private List<SecuritySignal> signals;
    private int riskScore;
    private String riskLevel;

    public CorrelatedThreat(String ipAddress, List<SecuritySignal> signals, int riskScore, String riskLevel) {
        this.ipAddress = ipAddress;
        this.signals = signals;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public List<SecuritySignal> getSignals() {
        return signals;
    }

    @Override
    public String toString() {
        return " THREAT DETECTED\n" +
                "IP: " + ipAddress + "\n" +
                "Risk Score: " + riskScore + "\n" +
                "Risk Level: " + riskLevel + "\n" +
                "Signals:\n" + signals + "\n";
    }
}
