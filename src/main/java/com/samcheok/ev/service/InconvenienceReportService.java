package com.samcheok.ev.service;

import com.samcheok.ev.dao.InconvenienceReportDao;
import com.samcheok.ev.dao.StationDao;
import com.samcheok.ev.domain.InconvenienceReport;
import com.samcheok.ev.domain.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * [팀원 D - 불편 제보/보안 리드]
 * 로그인 회원 불편 제보 등록·본인 수정·본인 삭제 + 관리자 처리 상태 전이 서비스
 */
@Service
public class InconvenienceReportService {

    private static final Set<String> VALID_CATEGORIES = Set.of("BROKEN", "FEE", "PARKING", "FACILITY");
    private static final Set<String> VALID_STATUSES = Set.of("RECEIVED", "IN_PROGRESS", "RESOLVED");

    private final InconvenienceReportDao reportDao;
    private final StationDao stationDao;

    public InconvenienceReportService(InconvenienceReportDao reportDao, StationDao stationDao) {
        this.reportDao = reportDao;
        this.stationDao = stationDao;
    }

    public List<InconvenienceReport> searchReports(Long regionId, Long stationId, String category, String status, String keyword) {
        return reportDao.search(regionId, stationId, category, status, keyword);
    }

    public InconvenienceReport getReportById(Long reportId) {
        return reportDao.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 불편 제보입니다. ID=" + reportId));
    }

    @Transactional
    public Long createReport(InconvenienceReport report, User author) {
        validateCategoryAndStation(report.getCategory(), report.getStationId());
        report.setUserId(author.getUserId());
        return reportDao.save(report);
    }

    @Transactional
    public void updateReport(Long reportId, InconvenienceReport updated, User requester) {
        InconvenienceReport existing = getReportById(reportId);
        verifyOwnerOrAdmin(existing, requester, "수정");
        validateCategoryAndStation(updated.getCategory(), updated.getStationId());
        reportDao.updateContent(reportId, updated.getStationId(), updated.getCategory(), updated.getTitle(), updated.getContent());
    }

    @Transactional
    public void deleteReport(Long reportId, User requester) {
        InconvenienceReport existing = getReportById(reportId);
        verifyOwnerOrAdmin(existing, requester, "삭제");
        reportDao.deleteById(reportId);
    }

    @Transactional
    public void updateStatusByAdmin(Long reportId, String newStatus, String adminReply, User admin) {
        if (admin == null || !admin.isAdmin()) {
            throw new SecurityException("관리자만 처리 상태를 변경할 수 있습니다.");
        }
        if (newStatus == null || !VALID_STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException("올바르지 않은 처리 상태입니다: " + newStatus);
        }
        getReportById(reportId);
        reportDao.updateStatus(reportId, newStatus, adminReply);
    }

    private void verifyOwnerOrAdmin(InconvenienceReport existing, User requester, String action) {
        if (requester == null) {
            throw new SecurityException("로그인이 필요합니다.");
        }
        boolean isOwner = existing.getUserId() != null && existing.getUserId().equals(requester.getUserId());
        if (!isOwner && !requester.isAdmin()) {
            throw new SecurityException("본인이 작성한 제보만 " + action + "할 수 있습니다.");
        }
    }

    private void validateCategoryAndStation(String category, Long stationId) {
        if (category == null || !VALID_CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("유효하지 않은 불편 유형입니다.");
        }
        if (stationId == null || stationDao.findById(stationId).isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 충전소입니다.");
        }
    }
}
