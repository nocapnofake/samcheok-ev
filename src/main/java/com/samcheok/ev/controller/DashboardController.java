package com.samcheok.ev.controller;

import com.samcheok.ev.domain.InconvenienceReport;
import com.samcheok.ev.domain.SyncBatchLog;
import com.samcheok.ev.dto.DiagnosisSummaryDto;
import com.samcheok.ev.service.EvDiagnosisService;
import com.samcheok.ev.service.EvSyncService;
import com.samcheok.ev.service.InconvenienceReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * [팀원 C] 삼척 전기차 충전 인프라 종합 대시보드 컨트롤러
 */
@Controller
public class DashboardController {

    private final EvDiagnosisService diagnosisService;
    private final InconvenienceReportService reportService;
    private final EvSyncService syncService;

    public DashboardController(EvDiagnosisService diagnosisService,
                               InconvenienceReportService reportService,
                               EvSyncService syncService) {
        this.diagnosisService = diagnosisService;
        this.reportService = reportService;
        this.syncService = syncService;
    }

    @GetMapping("/")
    public String home(Model model) {
        DiagnosisSummaryDto summary = diagnosisService.diagnoseAllRegions();
        List<InconvenienceReport> allReports = reportService.searchReports(null, null, null, null, null);
        List<InconvenienceReport> recentReports = allReports.size() > 5 ? allReports.subList(0, 5) : allReports;
        List<SyncBatchLog> recentBatches = syncService.getRecentBatches(3);

        model.addAttribute("summary", summary);
        model.addAttribute("recentReports", recentReports);
        model.addAttribute("recentBatches", recentBatches);
        model.addAttribute("liveApiConfigured", syncService.isLiveApiConfigured());
        model.addAttribute("activeMenu", "home");
        return "index";
    }
}
