package com.samcheok.ev.controller;

import com.samcheok.ev.dto.DiagnosisSummaryDto;
import com.samcheok.ev.service.EvDiagnosisService;
import com.samcheok.ev.service.EvExcelReportService;
import com.samcheok.ev.service.InconvenienceReportService;
import com.samcheok.ev.service.StationService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * [팀원 C - 지역별 진단·POI 리드] 읍면동 인프라 진단 및 엑셀(.xlsx) 내보내기 컨트롤러
 */
@Controller
@RequestMapping("/diagnosis")
public class DiagnosisController {

    private final EvDiagnosisService diagnosisService;
    private final StationService stationService;
    private final InconvenienceReportService reportService;
    private final EvExcelReportService excelReportService;

    public DiagnosisController(EvDiagnosisService diagnosisService,
                               StationService stationService,
                               InconvenienceReportService reportService,
                               EvExcelReportService excelReportService) {
        this.diagnosisService = diagnosisService;
        this.stationService = stationService;
        this.reportService = reportService;
        this.excelReportService = excelReportService;
    }

    @GetMapping
    public String diagnosisPage(Model model) {
        DiagnosisSummaryDto summary = diagnosisService.diagnoseAllRegions();
        model.addAttribute("summary", summary);
        model.addAttribute("activeMenu", "diagnosis");
        return "diagnosis";
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel() throws IOException {
        DiagnosisSummaryDto summary = diagnosisService.diagnoseAllRegions();
        byte[] bytes = excelReportService.generateDiagnosisWorkbook(
                summary,
                stationService.searchStations(null, null, null, null, null),
                reportService.searchReports(null, null, null, null, null)
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("samcheok_ev_diagnosis_report.xlsx", StandardCharsets.UTF_8)
                .build());
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
