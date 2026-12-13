package com.samcheok.ev;

import com.samcheok.ev.dao.ChargerHistoryDao;
import com.samcheok.ev.dao.UserDao;
import com.samcheok.ev.domain.ChargingStation;
import com.samcheok.ev.domain.InconvenienceReport;
import com.samcheok.ev.domain.SyncBatchLog;
import com.samcheok.ev.domain.User;
import com.samcheok.ev.dto.DiagnosisSummaryDto;
import com.samcheok.ev.dto.RegionDiagnosisDto;
import com.samcheok.ev.service.AuthService;
import com.samcheok.ev.service.EvDiagnosisService;
import com.samcheok.ev.service.EvExcelReportService;
import com.samcheok.ev.service.EvSyncService;
import com.samcheok.ev.service.InconvenienceReportService;
import com.samcheok.ev.service.StationService;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SamcheokEvServiceTest {

    @Autowired private EvSyncService syncService;
    @Autowired private StationService stationService;
    @Autowired private EvDiagnosisService diagnosisService;
    @Autowired private InconvenienceReportService reportService;
    @Autowired private EvExcelReportService excelReportService;
    @Autowired private AuthService authService;
    @Autowired private ChargerHistoryDao historyDao;
    @Autowired private UserDao userDao;

    @Test
    void evApiSyncAndStatusHistoryAccumulation() {
        int historyBefore = historyDao.countAll();
        User admin = userDao.findByUsername("admin").orElseThrow();

        SyncBatchLog batch = syncService.syncSamcheokChargers(admin.getUserId(), true);

        assertEquals("SUCCESS", batch.getStatus());
        assertEquals("SAMPLE_FALLBACK", batch.getSyncMode());
        assertEquals(32, batch.getFetchedCount());
        assertEquals(19, batch.getStationCount());
        assertEquals(32, batch.getChargerCount());
        assertEquals(historyBefore + 32, historyDao.countAll());

        // 법정동(대이리 → 신기면, 탕곡리 → 가곡면) 자동 매핑 검증
        List<ChargingStation> singi = stationService.searchStations(12L, null, null, null, null);
        assertTrue(singi.stream().anyMatch(s -> s.getStatNm().contains("환선굴")));
        List<ChargingStation> gagok = stationService.searchStations(11L, null, null, null, null);
        assertTrue(gagok.stream().anyMatch(s -> s.getStatNm().contains("유황온천")));
    }

    @Test
    void stationFourConditionCompositeSearch() {
        // 교동(1) + 환경부 + 급속 + 개방(N)
        List<ChargingStation> result = stationService.searchStations(1L, "환경부", "FAST", "N", null);
        assertFalse(result.isEmpty());
        for (ChargingStation s : result) {
            assertEquals(1L, s.getRegionId());
            assertEquals("환경부", s.getBusiNm());
            assertTrue(s.getFastChargers() > 0);
            assertEquals("N", s.getLimitYn());
        }

        // 이용제한 있음(Y) 필터 검증
        List<ChargingStation> limited = stationService.searchStations(null, null, null, "Y", null);
        assertFalse(limited.isEmpty());
        assertTrue(limited.stream().allMatch(s -> "Y".equals(s.getLimitYn())));
    }

    @Test
    void commonsMathRegionDiagnosisAndDeficitDetection() {
        DiagnosisSummaryDto summary = diagnosisService.diagnoseAllRegions();
        assertEquals(12, summary.getRegionList().size());
        assertTrue(summary.getMeanChargersPerRegion() > 0);
        assertTrue(summary.getStdChargersPerRegion() > 0);
        assertTrue(summary.getSevereDeficitCount() + summary.getDeficitCount() > 0);
        assertFalse(summary.getOperatorShares().isEmpty());

        // 노곡면(충전기 0대)은 반드시 심각 부족(SEVERE_DEFICIT) 및 평균 미만 판정
        RegionDiagnosisDto nogok = summary.getRegionList().stream()
                .filter(r -> "노곡면".equals(r.getRegionName()))
                .findFirst().orElseThrow();
        assertEquals("SEVERE_DEFICIT", nogok.getStatusGrade());
        assertTrue(nogok.isBelowAverage());
        assertTrue(nogok.getzScore() < 0);
    }

    @Test
    void reportCrudOwnershipSecurityAndAdminStatusFlow() {
        User member1 = userDao.findByUsername("member1").orElseThrow();
        User member2 = userDao.findByUsername("member2").orElseThrow();
        User admin = userDao.findByUsername("admin").orElseThrow();

        // 1. 등록
        InconvenienceReport form = new InconvenienceReport();
        form.setStationId(1L);
        form.setCategory("BROKEN");
        form.setTitle("테스트 제보: 커넥터 오류");
        form.setContent("충전 시작 버튼을 눌러도 반응이 없습니다.");
        Long reportId = reportService.createReport(form, member1);
        assertNotNull(reportId);

        // 2. 타인 수정·삭제 차단 (SecurityException)
        InconvenienceReport maliciousUpdate = new InconvenienceReport();
        maliciousUpdate.setStationId(1L);
        maliciousUpdate.setCategory("FEE");
        maliciousUpdate.setTitle("타인 변조 시도");
        maliciousUpdate.setContent("차단되어야 함");
        assertThrows(SecurityException.class, () -> reportService.updateReport(reportId, maliciousUpdate, member2));
        assertThrows(SecurityException.class, () -> reportService.deleteReport(reportId, member2));

        // 3. 본인 수정 허용
        form.setTitle("수정된 제보: 01번 커넥터 인식 불가");
        reportService.updateReport(reportId, form, member1);
        assertEquals("수정된 제보: 01번 커넥터 인식 불가", reportService.getReportById(reportId).getTitle());

        // 4. 관리자 상태 변경
        reportService.updateStatusByAdmin(reportId, "RESOLVED", "부품 교체 완료", admin);
        InconvenienceReport afterAdmin = reportService.getReportById(reportId);
        assertEquals("RESOLVED", afterAdmin.getStatus());
        assertEquals("부품 교체 완료", afterAdmin.getAdminReply());

        // 5. 본인 삭제
        reportService.deleteReport(reportId, member1);
        assertThrows(IllegalArgumentException.class, () -> reportService.getReportById(reportId));
    }

    @Test
    void apachePoiFourSheetExcelGenerationAndReParse() throws Exception {
        DiagnosisSummaryDto summary = diagnosisService.diagnoseAllRegions();
        byte[] bytes = excelReportService.generateDiagnosisWorkbook(
                summary,
                stationService.searchStations(null, null, null, null, null),
                reportService.searchReports(null, null, null, null, null)
        );
        assertTrue(bytes.length > 3000);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals(4, wb.getNumberOfSheets());
            assertEquals("요약 KPI", wb.getSheetName(0));
            assertEquals("읍면동별 진단표", wb.getSheetName(1));
            assertEquals("충전소 및 좌표 현황", wb.getSheetName(2));
            assertEquals("불편 제보 목록", wb.getSheetName(3));
            assertEquals(12, wb.getSheetAt(1).getLastRowNum()); // 12개 읍면동
        }
    }

    @Test
    void authBcryptRegistrationAndDuplicateCheck() {
        User created = authService.register("ev_tester", "pass1234", "테스트회원", "QA");
        assertNotNull(created.getUserId());
        assertNotEquals("pass1234", created.getPasswordHash());
        assertEquals("ev_tester", authService.authenticate("ev_tester", "pass1234").getUsername());
        assertThrows(IllegalArgumentException.class, () -> authService.authenticate("ev_tester", "wrongpw"));
        assertThrows(IllegalArgumentException.class, () -> authService.register("ev_tester", "pass1234", "중복", "QA"));
    }
}
