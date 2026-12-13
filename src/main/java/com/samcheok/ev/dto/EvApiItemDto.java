package com.samcheok.ev.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 환경부(한국환경공단) 전기자동차 충전소 정보 API(getChargerInfo) 공식 응답 항목 DTO
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class EvApiItemDto {
    private String statId;
    private String statNm;
    private String chgerId;
    private String chgerType;
    private String addr;
    private String lat;
    private String lng;
    private String useTime;
    private String busiId;
    private String busiNm;
    private String stat;
    private String statUpdDt;
    private String output;
    private String parkingFree;
    private String limitYn;
    private String limitDetail;
    private String delYn;

    public String getStatId() { return statId; }
    public void setStatId(String statId) { this.statId = statId; }
    public String getStatNm() { return statNm; }
    public void setStatNm(String statNm) { this.statNm = statNm; }
    public String getChgerId() { return chgerId; }
    public void setChgerId(String chgerId) { this.chgerId = chgerId; }
    public String getChgerType() { return chgerType; }
    public void setChgerType(String chgerType) { this.chgerType = chgerType; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getLat() { return lat; }
    public void setLat(String lat) { this.lat = lat; }
    public String getLng() { return lng; }
    public void setLng(String lng) { this.lng = lng; }
    public String getUseTime() { return useTime; }
    public void setUseTime(String useTime) { this.useTime = useTime; }
    public String getBusiId() { return busiId; }
    public void setBusiId(String busiId) { this.busiId = busiId; }
    public String getBusiNm() { return busiNm; }
    public void setBusiNm(String busiNm) { this.busiNm = busiNm; }
    public String getStat() { return stat; }
    public void setStat(String stat) { this.stat = stat; }
    public String getStatUpdDt() { return statUpdDt; }
    public void setStatUpdDt(String statUpdDt) { this.statUpdDt = statUpdDt; }
    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }
    public String getParkingFree() { return parkingFree; }
    public void setParkingFree(String parkingFree) { this.parkingFree = parkingFree; }
    public String getLimitYn() { return limitYn; }
    public void setLimitYn(String limitYn) { this.limitYn = limitYn; }
    public String getLimitDetail() { return limitDetail; }
    public void setLimitDetail(String limitDetail) { this.limitDetail = limitDetail; }
    public String getDelYn() { return delYn; }
    public void setDelYn(String delYn) { this.delYn = delYn; }
}
