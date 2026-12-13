package com.samcheok.ev.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class ChargingStation {
    private Long stationId;

    @NotBlank(message = "충전소 ID(statId)는 필수입니다.")
    @Size(max = 40)
    private String statId;

    @NotNull(message = "읍면동을 선택해 주세요.")
    private Long regionId;
    private String regionName;

    @NotBlank(message = "충전소명은 필수입니다.")
    @Size(max = 150)
    private String statNm;

    @NotBlank(message = "주소는 필수입니다.")
    @Size(max = 250)
    private String addr;

    private Double lat;
    private Double lng;
    private String busiId;

    @NotBlank(message = "운영기관명은 필수입니다.")
    @Size(max = 100)
    private String busiNm;

    private String useTime = "24시간 이용가능";
    private String parkingFree = "Y";
    private String limitYn = "N";
    private String limitDetail;
    private LocalDateTime updatedAt;

    // 목록 조회용 집계 필드
    private int totalChargers;
    private int fastChargers;
    private int slowChargers;
    private int availableChargers;
    private int brokenChargers;

    public Long getStationId() { return stationId; }
    public void setStationId(Long stationId) { this.stationId = stationId; }
    public String getStatId() { return statId; }
    public void setStatId(String statId) { this.statId = statId; }
    public Long getRegionId() { return regionId; }
    public void setRegionId(Long regionId) { this.regionId = regionId; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public String getStatNm() { return statNm; }
    public void setStatNm(String statNm) { this.statNm = statNm; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
    public String getBusiId() { return busiId; }
    public void setBusiId(String busiId) { this.busiId = busiId; }
    public String getBusiNm() { return busiNm; }
    public void setBusiNm(String busiNm) { this.busiNm = busiNm; }
    public String getUseTime() { return useTime; }
    public void setUseTime(String useTime) { this.useTime = useTime; }
    public String getParkingFree() { return parkingFree; }
    public void setParkingFree(String parkingFree) { this.parkingFree = parkingFree; }
    public String getLimitYn() { return limitYn; }
    public void setLimitYn(String limitYn) { this.limitYn = limitYn; }
    public String getLimitDetail() { return limitDetail; }
    public void setLimitDetail(String limitDetail) { this.limitDetail = limitDetail; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public int getTotalChargers() { return totalChargers; }
    public void setTotalChargers(int totalChargers) { this.totalChargers = totalChargers; }
    public int getFastChargers() { return fastChargers; }
    public void setFastChargers(int fastChargers) { this.fastChargers = fastChargers; }
    public int getSlowChargers() { return slowChargers; }
    public void setSlowChargers(int slowChargers) { this.slowChargers = slowChargers; }
    public int getAvailableChargers() { return availableChargers; }
    public void setAvailableChargers(int availableChargers) { this.availableChargers = availableChargers; }
    public int getBrokenChargers() { return brokenChargers; }
    public void setBrokenChargers(int brokenChargers) { this.brokenChargers = brokenChargers; }
}
