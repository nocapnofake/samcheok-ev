package com.samcheok.ev.service;

import com.samcheok.ev.domain.ChargingStation;
import com.samcheok.ev.domain.InconvenienceReport;
import com.samcheok.ev.dto.DiagnosisSummaryDto;
import com.samcheok.ev.dto.RegionDiagnosisDto;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * [팀원 C - 오픈소스 POI 리드]
 * [오픈소스 2] Apache POI 5.3.0 적용:
 * 삼척시 전기차 충전 인프라 지역별 진단표·충전소 목록·불편 제보 목록 4개 시트(.xlsx) 동적 생성
 */
@Service
public class EvExcelReportService {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public byte[] generateDiagnosisWorkbook(DiagnosisSummaryDto summary,
                                            List<ChargingStation> stations,
                                            List<InconvenienceReport> reports) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = createHeaderStyle(wb);
            CellStyle normalStyle = createCellStyle(wb, IndexedColors.WHITE);
            CellStyle alertStyle = createCellStyle(wb, IndexedColors.ROSE);
            CellStyle warnStyle = createCellStyle(wb, IndexedColors.LIGHT_YELLOW);

            buildSummarySheet(wb, summary, headerStyle, normalStyle);
            buildRegionDiagnosisSheet(wb, summary.getRegionList(), headerStyle, normalStyle, alertStyle, warnStyle);
            buildStationSheet(wb, stations, headerStyle, normalStyle);
            buildReportSheet(wb, reports, headerStyle, normalStyle);

            wb.write(out);
            return out.toByteArray();
        }
    }

    private void buildSummarySheet(Workbook wb, DiagnosisSummaryDto s, CellStyle headerStyle, CellStyle normalStyle) {
        Sheet sheet = wb.createSheet("요약 KPI");
        Row head = sheet.createRow(0);
        createCell(head, 0, "진단 지표 (삼척시 12개 읍·면·동)", headerStyle);
        createCell(head, 1, "산출 결과", headerStyle);
        createCell(head, 2, "비고 / 분석 방법", headerStyle);

        Object[][] rows = {
                {"총 충전소 수", s.getTotalStations() + "개소", "삼척시 등록 충전소 전체"},
                {"총 충전기 수 (급속 / 완속)", s.getTotalChargers() + "대 (" + s.getTotalFastChargers() + " / " + s.getTotalSlowChargers() + ")", "전체 급속 비율 " + s.getOverallFastRatioPct() + "%"},
                {"실시간 상태 요약", "대기 " + s.getTotalAvailableChargers() + " / 충전중 " + s.getTotalChargingChargers() + " / 이상·점검 " + s.getTotalIssueChargers(), "최신 동기화 기준"},
                {"읍면동별 충전기 평균 (μ)", s.getMeanChargersPerRegion() + "대", "Apache Commons Math DescriptiveStatistics"},
                {"읍면동별 충전기 표준편차 (σ)", s.getStdChargersPerRegion() + "대", "지역 간 편차 지표"},
                {"읍면동별 급속 비율 평균 / 표준편차", s.getMeanFastRatioPct() + "% / " + s.getStdFastRatioPct() + "%", "급속 인프라 균형도"},
                {"우선 확충 필요(심각 부족) 읍면동", s.getSevereDeficitCount() + "곳", "평균 미만 & Z-Score≤-0.6 또는 급속 0대"},
                {"평균 미만(부족) 읍면동", s.getDeficitCount() + "곳", "평균 충전기 수 또는 급속 비율 미달"},
                {"고장·점검 수 vs 불편 제보 상관계수(r / R²)", s.getCorrelationR() + " / " + s.getrSquared(), "Apache Commons Math SimpleRegression"},
                {"미처리 불편 제보 건수", s.getTotalOpenReports() + "건", "접수됨 + 확인·조치중 합계"}
        };

        for (int i = 0; i < rows.length; i++) {
            Row r = sheet.createRow(i + 1);
            createCell(r, 0, String.valueOf(rows[i][0]), normalStyle);
            createCell(r, 1, String.valueOf(rows[i][1]), normalStyle);
            createCell(r, 2, String.valueOf(rows[i][2]), normalStyle);
        }
        sheet.setColumnWidth(0, 10500);
        sheet.setColumnWidth(1, 9500);
        sheet.setColumnWidth(2, 12000);
    }

    private void buildRegionDiagnosisSheet(Workbook wb, List<RegionDiagnosisDto> list,
                                           CellStyle headerStyle, CellStyle normalStyle,
                                           CellStyle alertStyle, CellStyle warnStyle) {
        Sheet sheet = wb.createSheet("읍면동별 진단표");
        String[] headers = {"읍면동", "인구수", "충전소", "총 충전기", "급속", "완속", "급속비율(%)", "운영기관수", "가용률(%)", "Z-Score", "미처리 제보", "진단 판정"};
        Row head = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            createCell(head, i, headers[i], headerStyle);
        }

        int rowIdx = 1;
        for (RegionDiagnosisDto d : list) {
            Row r = sheet.createRow(rowIdx++);
            CellStyle style = "SEVERE_DEFICIT".equals(d.getStatusGrade()) ? alertStyle
                    : ("DEFICIT".equals(d.getStatusGrade()) ? warnStyle : normalStyle);
            createCell(r, 0, d.getRegionName(), style);
            createNumCell(r, 1, d.getPopulation(), style);
            createNumCell(r, 2, d.getStationCount(), style);
            createNumCell(r, 3, d.getTotalChargers(), style);
            createNumCell(r, 4, d.getFastChargers(), style);
            createNumCell(r, 5, d.getSlowChargers(), style);
            createNumCell(r, 6, d.getFastRatioPct(), style);
            createNumCell(r, 7, d.getOperatorCount(), style);
            createNumCell(r, 8, d.getAvailabilityRatePct(), style);
            createNumCell(r, 9, d.getzScore(), style);
            createNumCell(r, 10, d.getOpenReportCount(), style);
            createCell(r, 11, d.getStatusLabel(), style);
        }
        for (int i = 0; i < headers.length; i++) {
            sheet.setColumnWidth(i, i == 11 ? 6500 : 3400);
        }
    }

    private void buildStationSheet(Workbook wb, List<ChargingStation> stations, CellStyle headerStyle, CellStyle normalStyle) {
        Sheet sheet = wb.createSheet("충전소 및 좌표 현황");
        String[] headers = {"충전소ID", "읍면동", "충전소명", "운영기관", "주소", "위도(LAT)", "경도(LNG)", "이용제한", "급속", "완속", "사용가능"};
        Row head = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            createCell(head, i, headers[i], headerStyle);
        }
        int rowIdx = 1;
        for (ChargingStation s : stations) {
            Row r = sheet.createRow(rowIdx++);
            createCell(r, 0, s.getStatId(), normalStyle);
            createCell(r, 1, s.getRegionName(), normalStyle);
            createCell(r, 2, s.getStatNm(), normalStyle);
            createCell(r, 3, s.getBusiNm(), normalStyle);
            createCell(r, 4, s.getAddr(), normalStyle);
            createCell(r, 5, s.getLat() != null ? String.valueOf(s.getLat()) : "-", normalStyle);
            createCell(r, 6, s.getLng() != null ? String.valueOf(s.getLng()) : "-", normalStyle);
            createCell(r, 7, "Y".equals(s.getLimitYn()) ? "제한있음" : "개방", normalStyle);
            createNumCell(r, 8, s.getFastChargers(), normalStyle);
            createNumCell(r, 9, s.getSlowChargers(), normalStyle);
            createNumCell(r, 10, s.getAvailableChargers(), normalStyle);
        }
        sheet.setColumnWidth(0, 3600);
        sheet.setColumnWidth(1, 3000);
        sheet.setColumnWidth(2, 8000);
        sheet.setColumnWidth(3, 3800);
        sheet.setColumnWidth(4, 10500);
        sheet.setColumnWidth(5, 3600);
        sheet.setColumnWidth(6, 3600);
        sheet.setColumnWidth(7, 3000);
        sheet.setColumnWidth(8, 2400);
        sheet.setColumnWidth(9, 2400);
        sheet.setColumnWidth(10, 2800);
    }

    private void buildReportSheet(Workbook wb, List<InconvenienceReport> reports, CellStyle headerStyle, CellStyle normalStyle) {
        Sheet sheet = wb.createSheet("불편 제보 목록");
        String[] headers = {"번호", "읍면동", "충전소명", "유형", "제목", "작성자", "처리상태", "관리자 답변", "등록일시"};
        Row head = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            createCell(head, i, headers[i], headerStyle);
        }
        int rowIdx = 1;
        for (InconvenienceReport rep : reports) {
            Row r = sheet.createRow(rowIdx++);
            createNumCell(r, 0, rep.getReportId(), normalStyle);
            createCell(r, 1, rep.getRegionName(), normalStyle);
            createCell(r, 2, rep.getStationName(), normalStyle);
            createCell(r, 3, rep.getCategoryLabel(), normalStyle);
            createCell(r, 4, rep.getTitle(), normalStyle);
            createCell(r, 5, rep.getAuthorName(), normalStyle);
            createCell(r, 6, rep.getStatusLabel(), normalStyle);
            createCell(r, 7, rep.getAdminReply() != null ? rep.getAdminReply() : "", normalStyle);
            createCell(r, 8, rep.getCreatedAt() != null ? rep.getCreatedAt().format(DT_FMT) : "", normalStyle);
        }
        sheet.setColumnWidth(0, 2200);
        sheet.setColumnWidth(1, 3000);
        sheet.setColumnWidth(2, 7500);
        sheet.setColumnWidth(3, 4200);
        sheet.setColumnWidth(4, 9500);
        sheet.setColumnWidth(5, 3600);
        sheet.setColumnWidth(6, 3600);
        sheet.setColumnWidth(7, 9000);
        sheet.setColumnWidth(8, 4600);
    }

    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        setBorders(style);
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle createCellStyle(Workbook wb, IndexedColors bg) {
        CellStyle style = wb.createCellStyle();
        if (bg != IndexedColors.WHITE) {
            style.setFillForegroundColor(bg.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        setBorders(style);
        return style;
    }

    private void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private void createCell(Row row, int col, String value, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(value != null ? value : "");
        c.setCellStyle(style);
    }

    private void createNumCell(Row row, int col, double value, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(value);
        c.setCellStyle(style);
    }
}
