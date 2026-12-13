package com.samcheok.ev.domain;

import java.time.LocalDateTime;

public class Charger {
    private Long chargerPk;
    private Long stationId;
    private String chgerId;
    private String chgerType; // 01..11 공식 코드
    private String speedType; // FAST, SLOW
    private int outputKw;
    private String currentStat; // 1:통신이상, 2:충전대기, 3:충전중, 4:운영중지, 5:점검중, 9:상태미확인
    private String statUpdDt;
    private LocalDateTime updatedAt;

    public Long getChargerPk() { return chargerPk; }
    public void setChargerPk(Long chargerPk) { this.chargerPk = chargerPk; }
    public Long getStationId() { return stationId; }
    public void setStationId(Long stationId) { this.stationId = stationId; }
    public String getChgerId() { return chgerId; }
    public void setChgerId(String chgerId) { this.chgerId = chgerId; }
    public String getChgerType() { return chgerType; }
    public void setChgerType(String chgerType) { this.chgerType = chgerType; }
    public String getSpeedType() { return speedType; }
    public void setSpeedType(String speedType) { this.speedType = speedType; }
    public int getOutputKw() { return outputKw; }
    public void setOutputKw(int outputKw) { this.outputKw = outputKw; }
    public String getCurrentStat() { return currentStat; }
    public void setCurrentStat(String currentStat) { this.currentStat = currentStat; }
    public String getStatUpdDt() { return statUpdDt; }
    public void setStatUpdDt(String statUpdDt) { this.statUpdDt = statUpdDt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getSpeedLabel() {
        return "FAST".equals(speedType) ? "급속" : "완속";
    }

    public String getChgerTypeLabel() {
        return switch (chgerType != null ? chgerType : "") {
            case "01" -> "DC차데모";
            case "02" -> "AC완속";
            case "03" -> "DC차데모+AC3상";
            case "04" -> "DC콤보";
            case "05" -> "DC차데모+DC콤보";
            case "06" -> "DC차데모+AC3상+DC콤보";
            case "07" -> "AC3상";
            case "08" -> "DC콤보(완속)";
            case "09" -> "NACS";
            case "10" -> "DC콤보+NACS";
            default -> "기타(" + chgerType + ")";
        };
    }

    public String getStatLabel() {
        return statCodeToLabel(currentStat);
    }

    public static String statCodeToLabel(String code) {
        return switch (code != null ? code : "9") {
            case "1" -> "통신이상";
            case "2" -> "사용가능(대기)";
            case "3" -> "충전중";
            case "4" -> "운영중지";
            case "5" -> "점검중";
            default -> "상태미확인";
        };
    }
}
