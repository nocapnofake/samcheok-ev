package com.samcheok.ev.dto;

import java.util.List;

public class DiagnosisSummaryDto {
    private int totalStations;
    private int totalChargers;
    private int totalFastChargers;
    private int totalSlowChargers;
    private double overallFastRatioPct;
    private int totalAvailableChargers;
    private int totalChargingChargers;
    private int totalIssueChargers;
    private int totalOpenReports;

    // Apache Commons Math DescriptiveStatistics 결과
    private double meanChargersPerRegion;
    private double stdChargersPerRegion;
    private double meanFastRatioPct;
    private double stdFastRatioPct;

    // Apache Commons Math SimpleRegression 결과 (고장·점검 수 vs 불편 제보 건수)
    private double correlationR;
    private double rSquared;

    private int severeDeficitCount;
    private int deficitCount;
    private int adequateCount;

    private List<RegionDiagnosisDto> regionList;
    private List<OperatorShareDto> operatorShares;

    public int getTotalStations() { return totalStations; }
    public void setTotalStations(int totalStations) { this.totalStations = totalStations; }
    public int getTotalChargers() { return totalChargers; }
    public void setTotalChargers(int totalChargers) { this.totalChargers = totalChargers; }
    public int getTotalFastChargers() { return totalFastChargers; }
    public void setTotalFastChargers(int totalFastChargers) { this.totalFastChargers = totalFastChargers; }
    public int getTotalSlowChargers() { return totalSlowChargers; }
    public void setTotalSlowChargers(int totalSlowChargers) { this.totalSlowChargers = totalSlowChargers; }
    public double getOverallFastRatioPct() { return overallFastRatioPct; }
    public void setOverallFastRatioPct(double overallFastRatioPct) { this.overallFastRatioPct = overallFastRatioPct; }
    public int getTotalAvailableChargers() { return totalAvailableChargers; }
    public void setTotalAvailableChargers(int totalAvailableChargers) { this.totalAvailableChargers = totalAvailableChargers; }
    public int getTotalChargingChargers() { return totalChargingChargers; }
    public void setTotalChargingChargers(int totalChargingChargers) { this.totalChargingChargers = totalChargingChargers; }
    public int getTotalIssueChargers() { return totalIssueChargers; }
    public void setTotalIssueChargers(int totalIssueChargers) { this.totalIssueChargers = totalIssueChargers; }
    public int getTotalOpenReports() { return totalOpenReports; }
    public void setTotalOpenReports(int totalOpenReports) { this.totalOpenReports = totalOpenReports; }
    public double getMeanChargersPerRegion() { return meanChargersPerRegion; }
    public void setMeanChargersPerRegion(double meanChargersPerRegion) { this.meanChargersPerRegion = meanChargersPerRegion; }
    public double getStdChargersPerRegion() { return stdChargersPerRegion; }
    public void setStdChargersPerRegion(double stdChargersPerRegion) { this.stdChargersPerRegion = stdChargersPerRegion; }
    public double getMeanFastRatioPct() { return meanFastRatioPct; }
    public void setMeanFastRatioPct(double meanFastRatioPct) { this.meanFastRatioPct = meanFastRatioPct; }
    public double getStdFastRatioPct() { return stdFastRatioPct; }
    public void setStdFastRatioPct(double stdFastRatioPct) { this.stdFastRatioPct = stdFastRatioPct; }
    public double getCorrelationR() { return correlationR; }
    public void setCorrelationR(double correlationR) { this.correlationR = correlationR; }
    public double getrSquared() { return rSquared; }
    public void setrSquared(double rSquared) { this.rSquared = rSquared; }
    public int getSevereDeficitCount() { return severeDeficitCount; }
    public void setSevereDeficitCount(int severeDeficitCount) { this.severeDeficitCount = severeDeficitCount; }
    public int getDeficitCount() { return deficitCount; }
    public void setDeficitCount(int deficitCount) { this.deficitCount = deficitCount; }
    public int getAdequateCount() { return adequateCount; }
    public void setAdequateCount(int adequateCount) { this.adequateCount = adequateCount; }
    public List<RegionDiagnosisDto> getRegionList() { return regionList; }
    public void setRegionList(List<RegionDiagnosisDto> regionList) { this.regionList = regionList; }
    public List<OperatorShareDto> getOperatorShares() { return operatorShares; }
    public void setOperatorShares(List<OperatorShareDto> operatorShares) { this.operatorShares = operatorShares; }
}
