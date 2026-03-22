package com.sentinelsec.backend.utils;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.attribute.FileTime;
import java.util.concurrent.TimeUnit;

public class LogMonitor {

    public void startMonitoring(String filePath, Runnable onChange) {
        try {
            Path logPath = Paths.get(filePath);
            Path directory = logPath.getParent();
            WatchService watchService = FileSystems.getDefault().newWatchService();
            FileTime lastModified = Files.exists(logPath) ? Files.getLastModifiedTime(logPath) : FileTime.fromMillis(0);
            directory.register(
                    watchService,
                    StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_DELETE
            );
            System.out.println("Monitoring log file for changes: " + filePath);
            while (true) {
                boolean changed = false;

                WatchKey key = watchService.poll(1, TimeUnit.SECONDS);
                if (key != null) {
                    for (WatchEvent<?> event : key.pollEvents()) {
                        if (event.kind() == StandardWatchEventKinds.OVERFLOW) {
                            continue;
                        }
                        Path changedFile = (Path) event.context();
                        if (changedFile.endsWith(logPath.getFileName())) {
                            changed = true;
                        }
                    }
                    key.reset();
                }

                if (Files.exists(logPath)) {
                    FileTime currentModified = Files.getLastModifiedTime(logPath);
                    if (currentModified.compareTo(lastModified) > 0) {
                        lastModified = currentModified;
                        changed = true;
                    }
                }

                if (changed) {
                    System.out.println("Log file updated. Re-analyzing...");
                    onChange.run();
                }
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void watchLogFile(String filePath) {
        startMonitoring(filePath, () -> {
        });
    }
}
