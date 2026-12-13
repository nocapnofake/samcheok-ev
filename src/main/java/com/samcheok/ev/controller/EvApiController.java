package com.samcheok.ev.controller;

import com.samcheok.ev.domain.ChargingStation;
import com.samcheok.ev.domain.InconvenienceReport;
import com.samcheok.ev.domain.SyncBatchLog;
import com.samcheok.ev.dto.DiagnosisSummaryDto;
import com.samcheok.ev.service.EvDiagnosisService;
import com.samcheok.ev.service.EvSyncService;
import com.samcheok.ev.service.InconvenienceReportService;
import com.samcheok.ev.service.StationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * [팀원 C] JSON REST API 컨트롤러 (수업 Chapter 12/14 연계)
 */
@RestController
@RequestMapping("/api")
public class EvApiController {

    private final StationService stationService;
    private final EvDiagnosisService diagnosisService;
    private final InconvenienceReportService reportService;
    private final EvSyncService syncService;

    public EvApiController(StationService stationService,
                           EvDiagnosisService diagnosisService,
                           InconvenienceReportService reportService,
                           EvSyncService syncService) {
        this.stationService = stationService;
        this.diagnosisService = diagnosisService;
        this.reportService = reportService;
        this.syncService = syncService;
    }

    @GetMapping("/stations")
    public List<ChargingStation> stations(@RequestParam(required = false) Long regionId,
                                          @RequestParam(required = false) String busiNm,
                                          @RequestParam(required = false) String speedType,
                                          @RequestParam(required = false) String limitYn,
                                          @RequestParam(required = false) String keyword) {
        return stationService.searchStations(regionId, busiNm, speedType, limitYn, keyword);
    }

    @GetMapping("/diagnosis")
    public DiagnosisSummaryDto diagnosis() {
        return diagnosisService.diagnoseAllRegions();
    }

    @GetMapping("/reports")
    public List<InconvenienceReport> reports(@RequestParam(required = false) Long regionId,
                                             @RequestParam(required = false) Long stationId,
                                             @RequestParam(required = false) String category,
                                             @RequestParam(required = false) String status) {
        return reportService.searchReports(regionId, stationId, category, status, null);
    }

    @GetMapping("/sync/batches")
    public List<SyncBatchLog> batches() {
        return syncService.getRecentBatches(10);
    }
}
