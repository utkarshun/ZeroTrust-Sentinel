package com.sentinelsec.backend.service;

import com.sentinelsec.backend.model.CorrelatedThreat;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MitigationService {

    private final Set<String> bannedIps = new HashSet<>();
    private final Path banListPath = Paths.get("src/main/resources/banned_ips.txt");

    public void enforceMitigation(List<CorrelatedThreat> threats) {
        for (CorrelatedThreat threat : threats) {
            if (("CRITICAL".equals(threat.getRiskLevel()) || "HIGH".equals(threat.getRiskLevel())) 
                && !bannedIps.contains(threat.getIpAddress())) {
                banIp(threat.getIpAddress());
            }
        }
    }

    private void banIp(String ipAddress) {
        bannedIps.add(ipAddress);
        try {
            if (!Files.exists(banListPath.getParent())) {
                Files.createDirectories(banListPath.getParent());
            }
            if (!Files.exists(banListPath)) {
                Files.createFile(banListPath);
            }
            Files.writeString(banListPath, ipAddress + System.lineSeparator(), StandardOpenOption.APPEND);
            System.out.println("ACTIVE MITIGATION TRIGGERED: Banned IP " + ipAddress);
        } catch (IOException e) {
            System.err.println("Could not write to banned_ips.txt: " + e.getMessage());
        }
    }

    public Set<String> getBannedIps() {
        return bannedIps;
    }
}
