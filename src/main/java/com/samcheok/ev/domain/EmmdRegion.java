package com.samcheok.ev.domain;

public class EmmdRegion {
    private Long regionId;
    private String regionCode;
    private String regionName;
    private String regionType; // EUP, MYEON, DONG
    private int population;
    private String legalDongs;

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
    public String getLegalDongs() { return legalDongs; }
    public void setLegalDongs(String legalDongs) { this.legalDongs = legalDongs; }

    public String getRegionTypeLabel() {
        return switch (regionType != null ? regionType : "") {
            case "EUP" -> "읍";
            case "MYEON" -> "면";
            case "DONG" -> "동";
            default -> regionType;
        };
    }
}
