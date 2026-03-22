package com.sentinelsec.backend.utils;

import com.sentinelsec.backend.model.LogEntry;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class FileReaderUtil {

    public static List<LogEntry> readLogs(String filePath) {
        List<LogEntry> logs = new ArrayList<>();

        try (BufferedReader reader = createReader(filePath)) {
            if (reader == null) {
                throw new IllegalArgumentException(filePath + " (The system cannot find the path specified)");
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    continue;
                }

                String timestamp = parts[0];
                String ip = parts[1];
                String event = parts[2];
                logs.add(new LogEntry(timestamp, event, ip));
            }
        } catch (Exception e) {
            System.out.println("Error reading log file: " + e.getMessage());
        }

        return logs;
    }

    private static BufferedReader createReader(String filePath) throws Exception {
        File file = new File(filePath);
        if (file.exists()) {
            return new BufferedReader(new FileReader(file));
        }

        String resourcePath = filePath.replace('\\', '/');
        if (resourcePath.startsWith("src/main/resources/")) {
            resourcePath = resourcePath.substring("src/main/resources/".length());
        }

        InputStream stream = FileReaderUtil.class.getClassLoader().getResourceAsStream(resourcePath);
        if (stream == null && !resourcePath.startsWith("logs/")) {
            stream = FileReaderUtil.class.getClassLoader().getResourceAsStream("logs/" + resourcePath);
        }

        if (stream == null) {
            return null;
        }
        return new BufferedReader(new InputStreamReader(stream));
    }
}