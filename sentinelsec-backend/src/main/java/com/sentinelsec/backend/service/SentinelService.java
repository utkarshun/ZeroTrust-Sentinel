package com.sentinelsec.backend.service;

import com.sentinelsec.backend.correlation.CorrelationEngine;
import com.sentinelsec.backend.detector.BruteForceDetector;
import com.sentinelsec.backend.detector.DetectorManager;
import com.sentinelsec.backend.detector.SuspiciousIPDetector;
import com.sentinelsec.backend.detector.ThreatIntelDetector;
import com.sentinelsec.backend.detector.TimeBasedBruteForceDetector;
import com.sentinelsec.backend.model.CorrelatedThreat;
import com.sentinelsec.backend.model.LogEntry;
import com.sentinelsec.backend.model.SecuritySignal;
import com.sentinelsec.backend.model.ThreatEntity;
import com.sentinelsec.backend.response.ThreatHistoryResponse;
import com.sentinelsec.backend.utils.FileReaderUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.sentinelsec.backend.repository.ThreatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

@Service
public class SentinelService {

    private final ThreatRepository threatRepository;
    private final ObjectMapper objectMapper;
    private final List<LogEntry> liveLogs = new ArrayList<>();
    private final com.sentinelsec.backend.config.ThreatNotificationHandler threatNotificationHandler;
    private final MitigationService mitigationService;

    public SentinelService(ThreatRepository threatRepository, 
                           ObjectMapper objectMapper, 
                           com.sentinelsec.backend.config.ThreatNotificationHandler threatNotificationHandler,
                           MitigationService mitigationService) {
        this.threatRepository = threatRepository;
        this.objectMapper = objectMapper;
        this.threatNotificationHandler = threatNotificationHandler;
        this.mitigationService = mitigationService;
    }

    public void ingestLog(LogEntry log) {
        if (log.getTimestamp() == null) log.setTimestamp(LocalDateTime.now().toString());
        liveLogs.add(log);
        this.analyzeLogs();
        this.threatNotificationHandler.broadcastNewThreat();
    }

    @Transactional
    public List<com.sentinelsec.backend.model.CorrelatedThreat> analyzeLogs() {
        threatRepository.deleteAll(); // Prevents duplication of historic logs across re-runs
        List<LogEntry> logEntries = FileReaderUtil.readLogs("src/main/resources/logs/sample.log");
        logEntries.addAll(liveLogs);

        DetectorManager detectorManager = new DetectorManager();
        detectorManager.registerDetector(new BruteForceDetector());
        detectorManager.registerDetector(new SuspiciousIPDetector());
        detectorManager.registerDetector(new TimeBasedBruteForceDetector());
        detectorManager.registerDetector(new ThreatIntelDetector());
        detectorManager.registerDetector(new com.sentinelsec.backend.detector.MaliciousPayloadDetector());

        List<com.sentinelsec.backend.model.SecuritySignal> signals = detectorManager.runDetectors(logEntries);

        CorrelationEngine engine = new CorrelationEngine();
        List<CorrelatedThreat> threats = engine.correlate(signals);
        
        mitigationService.enforceMitigation(threats);

        for (CorrelatedThreat threat : threats) {
            ThreatEntity entity=new ThreatEntity(
                    threat.getIpAddress(),
                    threat.getRiskScore(),
                    threat.getRiskLevel(),
                    resolveLatestSignalTimestamp(threat.getSignals()),
                    serializeSignals(threat.getSignals())
            );
            threatRepository.save(entity);

        }
        return threats;

    }

    @Transactional(readOnly = true)
    public List<ThreatHistoryResponse> getHistory() {
        return threatRepository.findAll().stream()
                .map(this::toHistoryResponse)
                .toList();
    }

    private String resolveLatestSignalTimestamp(List<SecuritySignal> signals) {
        return signals.stream()
                .map(SecuritySignal::getTimestamp)
                .filter(java.util.Objects::nonNull)
                .max(Comparator.naturalOrder())
                .map(LocalDateTime::toString)
                .orElse(null);
    }

    private String serializeSignals(List<SecuritySignal> signals) {
        try {
            List<String> signalTypes = signals.stream()
                    .map(SecuritySignal::getSignalType)
                    .toList();
            return objectMapper.writeValueAsString(signalTypes);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize threat signals", ex);
        }
    }

    private ThreatHistoryResponse toHistoryResponse(ThreatEntity entity) {
        return new ThreatHistoryResponse(
                entity.getId(),
                entity.getIpAddress(),
                entity.getRiskScore(),
                entity.getRiskLevel(),
                entity.getTimestamp(),
                parseSignals(entity.getSignals())
        );
    }

    private JsonNode parseSignals(String rawSignals) {
        if (rawSignals == null || rawSignals.isBlank()) {
            return objectMapper.createArrayNode();
        }

        try {
            JsonNode firstPass = objectMapper.readTree(rawSignals);
            if (firstPass.isTextual()) {
                String maybeJson = firstPass.asText();
                JsonNode secondPass = objectMapper.readTree(maybeJson);
                return secondPass != null ? secondPass : objectMapper.createArrayNode();
            }
            return firstPass;
        } catch (JsonProcessingException ex) {
            ArrayNode fallback = objectMapper.createArrayNode();
            fallback.add(rawSignals);
            return fallback;
        }
    }
}