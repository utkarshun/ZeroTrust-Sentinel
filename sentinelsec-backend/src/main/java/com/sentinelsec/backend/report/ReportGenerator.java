package com.sentinelsec.backend.report;

import com.sentinelsec.backend.model.LogEntry;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportGenerator {
    public void generateReport(List<LogEntry>entries){
        int successCount=0;
        int failedCount=0;
        Map<String,Integer> failedAttempts=new HashMap<>();
        for(LogEntry entry:entries){
            if("LOGIN_SUCCESS".equals(entry.getEventType())){
                successCount++;
            }
            if("LOGIN_FAILED".equals(entry.getEventType())){
                failedCount++;
                String ip=entry.getIpAddress();
                failedAttempts.put(ip,failedAttempts.getOrDefault(ip,0)+1);
            }
        }
        StringBuilder report=new StringBuilder();
        report.append("\n====== SentinelSec Security Report =======");
        report.append("Total Logs Analyzed: ").append(entries.size()).append("\n");
        report.append("Successful Logins: ").append(successCount).append("\n");
        report.append("Failed Logins: ").append(failedCount).append("\n\n");
        report.append("Brute Force IPs:\n");
        for(Map.Entry<String,Integer> record:failedAttempts.entrySet()){
            if(record.getValue()>=5){
                report.append(record.getKey()).append("\n");
            }
        }
        System.out.println("\n=========================================\n");
        System.out.println(report);
        writeReportToFile(report.toString());
    }
    private void writeReportToFile(String report){
        try{
            FileWriter writer=new FileWriter("security_report.txt");
            writer.write(report);
            writer.close();
            System.out.println("Security report saved to security_report.txt");
        }
        catch (IOException e){
            System.err.println("Error writing report file: " + e.getMessage());
        }
    }
}
