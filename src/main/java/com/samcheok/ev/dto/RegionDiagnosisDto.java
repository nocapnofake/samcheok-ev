package com.samcheok.ev.dto;

public class RegionDiagnosisDto {
    private Long regionId;
    private String regionCode;
    private String regionName;
    private String regionType;
    private int population;
    private int stationCount;
    private int totalChargers;
    private int fastChargers;
    private int slowChargers;
    private double fastRatioPct;
    private int operatorCount;
    private int availableChargers;
    private int chargingChargers;
    private int issueChargers; // 통신이상(1), 운영중지(4), 점검중(5)
    private double availabilityRatePct;
    private double chargersPer10kPop;
    private double zScore;
    private int openReportCount;
    private String statusGrade; // SEVERE_DEFICIT, DEFICIT, ADEQUATE
    private String statusLabel;
    private boolean belowAverage;

    public Long getRegionId() { return regionId; }
    public void setRegionId(Long regionId) { this.regionId = regionId; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public String getRegionType() { return regionType; }
    public void setRegionType(String regionType) { this.regionType = regionType; }
    public int getPopulation() { return population; }
    public void setPopulation(int population) { this.population = population; }
    public int getStationCount() { return stationCount; }
    public void setStationCount(int stationCount) { this.stationCount = stationCount; }
    public int getTotalChargers() { return totalChargers; }
    public void setTotalChargers(int totalChargers) { this.totalChargers = totalChargers; }
    public int getFastChargers() { return fastChargers; }
    public void setFastChargers(int fastChargers) { this.fastChargers = fastChargers; }
    public int getSlowChargers() { return slowChargers; }
    public void setSlowChargers(int slowChargers) { this.slowChargers = slowChargers; }
    public double getFastRatioPct() { return fastRatioPct; }
    public void setFastRatioPct(double fastRatioPct) { this.fastRatioPct = fastRatioPct; }
    public int getOperatorCount() { return operatorCount; }
    public void setOperatorCount(int operatorCount) { this.operatorCount = operatorCount; }
    public int getAvailableChargers() { return availableChargers; }
    public void setAvailableChargers(int availableChargers) { this.availableChargers = availableChargers; }
    public int getChargingChargers() { return chargingChargers; }
    public void setChargingChargers(int chargingChargers) { this.chargingChargers = chargingChargers; }
    public int getIssueChargers() { return issueChargers; }
    public void setIssueChargers(int issueChargers) { this.issueChargers = issueChargers; }
    public double getAvailabilityRatePct() { return availabilityRatePct; }
    public void setAvailabilityRatePct(double availabilityRatePct) { this.availabilityRatePct = availabilityRatePct; }
    public double getChargersPer10kPop() { return chargersPer10kPop; }
    public void setChargersPer10kPop(double chargersPer10kPop) { this.chargersPer10kPop = chargersPer10kPop; }
    public double getzScore() { return zScore; }
    public void setzScore(double zScore) { this.zScore = zScore; }
    public int getOpenReportCount() { return openReportCount; }
    public void setOpenReportCount(int openReportCount) { this.openReportCount = openReportCount; }
    public String getStatusGrade() { return statusGrade; }
    public void setStatusGrade(String statusGrade) { this.statusGrade = statusGrade; }
    public String getStatusLabel() { return statusLabel; }
    public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }
    public boolean isBelowAverage() { return belowAverage; }
    public void setBelowAverage(boolean belowAverage) { this.belowAverage = belowAverage; }
}
