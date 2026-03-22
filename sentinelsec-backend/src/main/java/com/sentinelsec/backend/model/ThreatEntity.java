package com.sentinelsec.backend.model;
import jakarta.persistence.*;
@Entity
public class ThreatEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ipAddress;
    private int riskScore;
    private String riskLevel;
    private String timestamp;
    @Lob
    private String signals;

    public ThreatEntity(){}
    public ThreatEntity(String ipAddress,int riskScore,String riskLevel){
        this.ipAddress=ipAddress;
        this.riskScore=riskScore;
        this.riskLevel=riskLevel;
    }
    public ThreatEntity(String ipAddress,int riskScore,String riskLevel,String timestamp,String signals){
        this.ipAddress=ipAddress;
        this.riskScore=riskScore;
        this.riskLevel=riskLevel;
        this.timestamp=timestamp;
        this.signals=signals;
    }
    public Long getId(){return id;}
    public String getIpAddress(){return ipAddress; }
    public int getRiskScore(){return riskScore;}
    public String getRiskLevel(){return riskLevel;}
    public String getTimestamp(){return timestamp != null ? timestamp : "N/A";}
    public String getSignals(){return signals != null ? signals : "[]";}
    public void setId(Long id){this.id=id;}
    public void setIpAddress(String ipAddress){this.ipAddress=ipAddress;}
    public void setRiskScore(int riskScore){this.riskScore=riskScore;}
    public void setRiskLevel(String riskLevel){this.riskLevel=riskLevel;}
    public void setTimestamp(String timestamp){this.timestamp=timestamp;}
    public void setSignals(String signals){this.signals=signals;}
}
