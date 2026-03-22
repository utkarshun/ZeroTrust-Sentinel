package com.sentinelsec.backend.response;

import com.sentinelsec.backend.model.CorrelatedThreat;

import java.util.List;

public class ResponseEngine {
    public void respond(List<CorrelatedThreat> threats) {
        for (CorrelatedThreat threat : threats) {
            ResponseAction action = decideAction(threat.getRiskLevel());
            switch (action) {
                case BLOCK_IP:
                    blockIP(threat);
                    break;
                case ALERT:
                    sendAlert(threat);
                    break;
                case LOG:
                    logThreat(threat);
                    break;
                case IGNORE:
                    break;
                default:
                    break;
            }
        }
    }

    private ResponseAction decideAction(String riskLevel) {
        return switch (riskLevel) {
            case "CRITICAL" -> ResponseAction.BLOCK_IP;
            case "HIGH" -> ResponseAction.ALERT;
            case "MEDIUM" -> ResponseAction.LOG;
            default -> ResponseAction.IGNORE;
        };
    }

    private void blockIP(CorrelatedThreat threat) {
        System.out.println("BLOCKING IP: " + threat.getIpAddress());
    }

    private void sendAlert(CorrelatedThreat threat) {
        System.out.println("ALERT: Suspicious activity from IP: " + threat.getIpAddress());
    }

    private void logThreat(CorrelatedThreat threat) {
        System.out.println("LOG : Medium risk activity from IP: " + threat.getIpAddress());
    }
}
