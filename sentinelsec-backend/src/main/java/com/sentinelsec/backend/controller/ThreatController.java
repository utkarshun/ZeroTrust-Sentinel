package com.sentinelsec.backend.controller;

import com.sentinelsec.backend.model.CorrelatedThreat;
import com.sentinelsec.backend.response.ThreatHistoryResponse;
import com.sentinelsec.backend.service.SentinelService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import com.sentinelsec.backend.service.MitigationService;

@RestController
@RequestMapping("/api")
@CrossOrigin("http://localhost:4200")
public class ThreatController {

    private final SentinelService sentinelService;
    private final MitigationService mitigationService;

    // Constructor injection (BEST PRACTICE)
    public ThreatController(SentinelService sentinelService, MitigationService mitigationService) {
        this.sentinelService = sentinelService;
        this.mitigationService = mitigationService;
    }

    @GetMapping("/analyze")
    public ResponseEntity<List<CorrelatedThreat>> analyze() {
        return ResponseEntity.ok()
                .headers(noCacheHeaders())
                .body(sentinelService.analyzeLogs());
    }

    @GetMapping("/banned-ips")
    public ResponseEntity<Set<String>> getBannedIps() {
        return ResponseEntity.ok(mitigationService.getBannedIps());
    }

    @PostMapping("/logs/ingest")
    public ResponseEntity<String> ingestLog(@RequestBody com.sentinelsec.backend.model.LogEntry log) {
        sentinelService.ingestLog(log);
        return ResponseEntity.ok("Log ingested successfully");
    }

    @GetMapping("/history")
    public ResponseEntity<List<ThreatHistoryResponse>> getHistory() {
        return ResponseEntity.ok()
                .headers(noCacheHeaders())
                .body(sentinelService.getHistory());
    }

    private HttpHeaders noCacheHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate, max-age=0");
        headers.set(HttpHeaders.PRAGMA, "no-cache");
        headers.set(HttpHeaders.EXPIRES, "0");
        return headers;
    }
}