package com.samcheok.ev.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class InconvenienceReport {
    private Long reportId;

    @NotNull(message = "대상 충전소를 선택해 주세요.")
    private Long stationId;
    private String stationName;
    private String regionName;

    private Long userId;
    private String authorName;
    private String authorUsername;

    @NotBlank(message = "불편 유형을 선택해 주세요.")
    private String category; // BROKEN, FEE, PARKING, FACILITY

    @NotBlank(message = "제보 제목을 입력해 주세요.")
    @Size(max = 150)
    private String title;

    @NotBlank(message = "불편 상세 내용을 입력해 주세요.")
    @Size(max = 1500)
    private String content;

    private String status = "RECEIVED"; // RECEIVED, IN_PROGRESS, RESOLVED
    private String adminReply;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public Long getStationId() { return stationId; }
    public void setStationId(Long stationId) { this.stationId = stationId; }
    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAdminReply() { return adminReply; }
    public void setAdminReply(String adminReply) { this.adminReply = adminReply; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCategoryLabel() {
        return switch (category != null ? category : "") {
            case "BROKEN" -> "고장·통신이상";
            case "FEE" -> "요금·결제 오류";
            case "PARKING" -> "주차 방해·점유";
            case "FACILITY" -> "시설·진입 불편";
            default -> category;
        };
    }

    public String getStatusLabel() {
        return switch (status != null ? status : "") {
            case "RECEIVED" -> "접수됨";
            case "IN_PROGRESS" -> "확인·조치중";
            case "RESOLVED" -> "처리완료";
            default -> status;
        };
    }
}
