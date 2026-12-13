package com.samcheok.ev.dto;

public class OperatorShareDto {
    private String busiNm;
    private int stationCount;
    private int chargerCount;
    private int fastCount;
    private double sharePct;

    public String getBusiNm() { return busiNm; }
    public void setBusiNm(String busiNm) { this.busiNm = busiNm; }
    public int getStationCount() { return stationCount; }
    public void setStationCount(int stationCount) { this.stationCount = stationCount; }
    public int getChargerCount() { return chargerCount; }
    public void setChargerCount(int chargerCount) { this.chargerCount = chargerCount; }
    public int getFastCount() { return fastCount; }
    public void setFastCount(int fastCount) { this.fastCount = fastCount; }
    public double getSharePct() { return sharePct; }
    public void setSharePct(double sharePct) { this.sharePct = sharePct; }
}
