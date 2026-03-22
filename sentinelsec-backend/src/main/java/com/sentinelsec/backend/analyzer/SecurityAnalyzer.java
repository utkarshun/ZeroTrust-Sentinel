package com.sentinelsec.backend.analyzer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SecurityAnalyzer {

    private final com.sentinelsec.backend.parser.LogParser parser;

    public SecurityAnalyzer() {
        parser = new com.sentinelsec.backend.parser.LogParser();
    }

    public List<com.sentinelsec.backend.model.LogEntry> analyzeLogs(List<String> logLines) {

        List<com.sentinelsec.backend.model.LogEntry> entries = new ArrayList<>();

        int numberOfThreads = Runtime.getRuntime().availableProcessors();

        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);

        List<Future<List<com.sentinelsec.backend.model.LogEntry>>> futures = new ArrayList<>();

        int chunkSize = logLines.size() / numberOfThreads;

        for (int i = 0; i < numberOfThreads; i++) {

            int start = i * chunkSize;
            int end = (i == numberOfThreads - 1) ? logLines.size() : start + chunkSize;

            List<String> chunk = logLines.subList(start, end);

            Callable<List<com.sentinelsec.backend.model.LogEntry>> task = () -> parseChunk(chunk);

            Future<List<com.sentinelsec.backend.model.LogEntry>> future = executor.submit(task);

            futures.add(future);
        }

        for (Future<List<com.sentinelsec.backend.model.LogEntry>> future : futures) {
            try {
                entries.addAll(future.get());
            } catch (Exception e) {
                System.err.println("Failed to parse log chunk: " + e.getMessage());
            }
        }

        executor.shutdown();

        return entries;
    }

    private List<com.sentinelsec.backend.model.LogEntry> parseChunk(List<String> chunk) {

        List<com.sentinelsec.backend.model.LogEntry> result = new ArrayList<>();

        for (String line : chunk) {

            com.sentinelsec.backend.model.LogEntry entry = parser.parseLine(line);

            if (entry != null) {
                result.add(entry);
            }
        }

        return result;
    }
}