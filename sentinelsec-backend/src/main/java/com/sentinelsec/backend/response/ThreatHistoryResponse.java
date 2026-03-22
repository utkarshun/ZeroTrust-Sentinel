
package com.sentinelsec.backend.response;

import com.fasterxml.jackson.databind.JsonNode;

public class ThreatHistoryResponse {
    private final Long id;
    private final String ipAddress;
    private final int riskScore;
    private final String riskLevel;
    private final String timestamp;
    private final JsonNode signals;

    public ThreatHistoryResponse(Long id,
                                 String ipAddress,
                                 int riskScore,
                                 String riskLevel,
                                 String timestamp,
                                 JsonNode signals) {
        this.id = id;
        this.ipAddress = ipAddress;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.timestamp = timestamp;
        this.signals = signals;
    }

    public Long getId() {
        return id;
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

    public String getTimestamp() {
        return timestamp;
    }

    public JsonNode getSignals() {
        return signals;
    }
}

