package com.sentinelsec.backend.detector;

import com.sentinelsec.backend.model.LogEntry;

import java.util.List;

public interface AttackDetector {
    void detect(List<LogEntry> entries);
}
