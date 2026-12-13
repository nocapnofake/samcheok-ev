package com.samcheok.ev.service;

import com.samcheok.ev.dao.RegionDao;
import com.samcheok.ev.dto.DiagnosisSummaryDto;
import com.samcheok.ev.dto.OperatorShareDto;
import com.samcheok.ev.dto.RegionDiagnosisDto;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * [팀원 C - 지역별 진단·오픈소스 리드]
 * [오픈소스 1] Apache Commons Math 3.6.1 적용:
 * - DescriptiveStatistics: 삼척시 12개 읍·면·동별 충전기 수 및 급속 비율의 평균(μ)·표준편차(σ)·Z-Score 산출
 * - 평균보다 부족한 읍면동 자동 판정 (SEVERE_DEFICIT / DEFICIT / ADEQUATE)
 * - SimpleRegression: 고장·점검 충전기 수와 불편 제보 건수 간 상관분석(r, R²)
 */
@Service
public class EvDiagnosisService {

    private final RegionDao regionDao;

    public EvDiagnosisService(RegionDao regionDao) {
        this.regionDao = regionDao;
    }

    public DiagnosisSummaryDto diagnoseAllRegions() {
        List<RegionDiagnosisDto> regions = regionDao.findAllRegionBaseStats();
        List<OperatorShareDto> operators = regionDao.findOperatorDistribution();

        DescriptiveStatistics chargerStats = new DescriptiveStatistics();
        DescriptiveStatistics fastRatioStats = new DescriptiveStatistics();
        SimpleRegression issueReportRegression = new SimpleRegression();

        int totalStations = 0;
        int totalChargers = 0;
        int totalFast = 0;
        int totalSlow = 0;
        int totalAvail = 0;
        int totalCharging = 0;
        int totalIssue = 0;
        int totalOpenReports = 0;

        for (RegionDiagnosisDto r : regions) {
            totalStations += r.getStationCount();
            totalChargers += r.getTotalChargers();
            totalFast += r.getFastChargers();
            totalSlow += r.getSlowChargers();
            totalAvail += r.getAvailableChargers();
            totalCharging += r.getChargingChargers();
            totalIssue += r.getIssueChargers();
            totalOpenReports += r.getOpenReportCount();

            double fastRatio = r.getTotalChargers() > 0
                    ? (r.getFastChargers() * 100.0) / r.getTotalChargers() : 0.0;
            r.setFastRatioPct(round1(fastRatio));

            double availRate = r.getTotalChargers() > 0
                    ? ((r.getAvailableChargers() + r.getChargingChargers()) * 100.0) / r.getTotalChargers() : 0.0;
            r.setAvailabilityRatePct(round1(availRate));

            double per10k = r.getPopulation() > 0
                    ? (r.getTotalChargers() * 10000.0) / r.getPopulation() : 0.0;
            r.setChargersPer10kPop(round2(per10k));

            chargerStats.addValue(r.getTotalChargers());
            fastRatioStats.addValue(fastRatio);
            issueReportRegression.addData(r.getIssueChargers(), r.getOpenReportCount());
        }

        double meanChargers = chargerStats.getN() > 0 ? chargerStats.getMean() : 0.0;
        double stdChargers = chargerStats.getN() > 1 ? chargerStats.getStandardDeviation() : 0.0;
        double meanFastRatio = fastRatioStats.getN() > 0 ? fastRatioStats.getMean() : 0.0;
        double stdFastRatio = fastRatioStats.getN() > 1 ? fastRatioStats.getStandardDeviation() : 0.0;

        int severeCnt = 0;
        int deficitCnt = 0;
        int adequateCnt = 0;

        for (RegionDiagnosisDto r : regions) {
            double z = stdChargers > 0.0001 ? (r.getTotalChargers() - meanChargers) / stdChargers : 0.0;
            r.setzScore(round2(z));

            boolean belowAvgChargers = r.getTotalChargers() < meanChargers;
            r.setBelowAverage(belowAvgChargers);

            // 평균·표준편차 기반 부족 지역 판정 업무 규칙
            if (r.getTotalChargers() == 0 || (belowAvgChargers && (z <= -0.6 || r.getFastChargers() == 0))) {
                r.setStatusGrade("SEVERE_DEFICIT");
                r.setStatusLabel("우선 확충 필요 (심각 부족)");
                severeCnt++;
            } else if (belowAvgChargers) {
                r.setStatusGrade("DEFICIT");
                r.setStatusLabel("평균 미만 (부족)");
                deficitCnt++;
            } else {
                r.setStatusGrade("ADEQUATE");
                r.setStatusLabel("평균 이상 (양호)");
                adequateCnt++;
            }
        }

        // 부족도가 심한(충전기 적은) 지역 우선 정렬
        regions.sort(Comparator.comparingInt(RegionDiagnosisDto::getTotalChargers)
                .thenComparingDouble(RegionDiagnosisDto::getFastRatioPct));

        // 운영기관 점유율 계산
        for (OperatorShareDto op : operators) {
            double share = totalChargers > 0 ? (op.getChargerCount() * 100.0) / totalChargers : 0.0;
            op.setSharePct(round1(share));
        }

        DiagnosisSummaryDto summary = new DiagnosisSummaryDto();
        summary.setTotalStations(totalStations);
        summary.setTotalChargers(totalChargers);
        summary.setTotalFastChargers(totalFast);
        summary.setTotalSlowChargers(totalSlow);
        summary.setOverallFastRatioPct(totalChargers > 0 ? round1((totalFast * 100.0) / totalChargers) : 0.0);
        summary.setTotalAvailableChargers(totalAvail);
        summary.setTotalChargingChargers(totalCharging);
        summary.setTotalIssueChargers(totalIssue);
        summary.setTotalOpenReports(totalOpenReports);

        summary.setMeanChargersPerRegion(round2(meanChargers));
        summary.setStdChargersPerRegion(round2(stdChargers));
        summary.setMeanFastRatioPct(round1(meanFastRatio));
        summary.setStdFastRatioPct(round1(stdFastRatio));

        double rVal = issueReportRegression.getR();
        double r2Val = issueReportRegression.getRSquare();
        summary.setCorrelationR(Double.isNaN(rVal) ? 0.0 : round3(rVal));
        summary.setrSquared(Double.isNaN(r2Val) ? 0.0 : round3(r2Val));

        summary.setSevereDeficitCount(severeCnt);
        summary.setDeficitCount(deficitCnt);
        summary.setAdequateCount(adequateCnt);
        summary.setRegionList(regions);
        summary.setOperatorShares(operators);
        return summary;
    }

    private double round1(double v) { return Math.round(v * 10.0) / 10.0; }
    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private double round3(double v) { return Math.round(v * 1000.0) / 1000.0; }
}
