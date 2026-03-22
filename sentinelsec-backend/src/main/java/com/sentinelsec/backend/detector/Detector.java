package com.sentinelsec.backend.detector;

import com.sentinelsec.backend.model.LogEntry;
import com.sentinelsec.backend.model.SecuritySignal;

import java.util.List;

public interface Detector {
    List<SecuritySignal> detect(List<LogEntry> logs);
}
