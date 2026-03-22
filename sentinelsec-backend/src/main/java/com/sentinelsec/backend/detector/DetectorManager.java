package com.sentinelsec.backend.detector;

import com.sentinelsec.backend.model.LogEntry;
import com.sentinelsec.backend.model.SecuritySignal;

import java.util.ArrayList;
import java.util.List;

public class DetectorManager {
    private final List<Detector> detectors = new ArrayList<>();

    public void registerDetector(Detector detector) {
        detectors.add(detector);
    }

    public List<SecuritySignal> runDetectors(List<LogEntry> logs) {
        List<SecuritySignal> allSignals = new ArrayList<>();
        for (Detector detector : detectors) {
            allSignals.addAll(detector.detect(logs));
        }
        return allSignals;
    }
}
