package com.samcheok.ev.domain;

import java.time.LocalDateTime;

public class SyncBatchLog {
    private Long batchId;
    private Long triggeredBy;
    private String triggeredByName;
    private String syncMode; // LIVE_API, SAMPLE_FALLBACK
    private int fetchedCount;
    private int stationCount;
    private int chargerCount;
    private String status; // SUCCESS, FAILED
    private String message;
    private LocalDateTime syncedAt;

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }
    public Long getTriggeredBy() { return triggeredBy; }
    public void setTriggeredBy(Long triggeredBy) { this.triggeredBy = triggeredBy; }
    public String getTriggeredByName() { return triggeredByName; }
    public void setTriggeredByName(String triggeredByName) { this.triggeredByName = triggeredByName; }
    public String getSyncMode() { return syncMode; }
    public void setSyncMode(String syncMode) { this.syncMode = syncMode; }
    public int getFetchedCount() { return fetchedCount; }
    public void setFetchedCount(int fetchedCount) { this.fetchedCount = fetchedCount; }
    public int getStationCount() { return stationCount; }
    public void setStationCount(int stationCount) { this.stationCount = stationCount; }
    public int getChargerCount() { return chargerCount; }
    public void setChargerCount(int chargerCount) { this.chargerCount = chargerCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getSyncedAt() { return syncedAt; }
    public void setSyncedAt(LocalDateTime syncedAt) { this.syncedAt = syncedAt; }
}
