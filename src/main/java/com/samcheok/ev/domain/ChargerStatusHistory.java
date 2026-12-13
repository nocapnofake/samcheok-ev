package com.samcheok.ev.domain;

import java.time.LocalDateTime;

public class ChargerStatusHistory {
    private Long historyId;
    private Long chargerPk;
    private String chgerId;
    private String statNm;
    private Long batchId;
    private String statCode;
    private LocalDateTime recordedAt;

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }
    public Long getChargerPk() { return chargerPk; }
    public void setChargerPk(Long chargerPk) { this.chargerPk = chargerPk; }
    public String getChgerId() { return chgerId; }
    public void setChgerId(String chgerId) { this.chgerId = chgerId; }
    public String getStatNm() { return statNm; }
    public void setStatNm(String statNm) { this.statNm = statNm; }
    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }
    public String getStatCode() { return statCode; }
    public void setStatCode(String statCode) { this.statCode = statCode; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }

    public String getStatLabel() {
        return Charger.statCodeToLabel(statCode);
    }
}
