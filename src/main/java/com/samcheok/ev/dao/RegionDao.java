package com.samcheok.ev.dao;

import com.samcheok.ev.domain.EmmdRegion;
import com.samcheok.ev.dto.OperatorShareDto;
import com.samcheok.ev.dto.RegionDiagnosisDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * [팀원 A & C] 삼척시 12개 읍·면·동 마스터 및 지역별·운영기관별 다중 JOIN 집계 DAO
 */
@Repository
public class RegionDao {

    private final JdbcTemplate jdbcTemplate;

    public RegionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<EmmdRegion> rowMapper = (rs, rowNum) -> {
        EmmdRegion r = new EmmdRegion();
        r.setRegionId(rs.getLong("REGION_ID"));
        r.setRegionCode(rs.getString("REGION_CODE"));
        r.setRegionName(rs.getString("REGION_NAME"));
        r.setRegionType(rs.getString("REGION_TYPE"));
        r.setPopulation(rs.getInt("POPULATION"));
        r.setLegalDongs(rs.getString("LEGAL_DONGS"));
        return r;
    };

    public List<EmmdRegion> findAll() {
        return jdbcTemplate.query("SELECT * FROM EMMD_REGION ORDER BY REGION_ID", rowMapper);
    }

    public Optional<EmmdRegion> findById(Long regionId) {
        List<EmmdRegion> list = jdbcTemplate.query("SELECT * FROM EMMD_REGION WHERE REGION_ID = ?", rowMapper, regionId);
        return list.stream().findFirst();
    }

    /**
     * 12개 읍·면·동별 충전소 수, 급속/완속 충전기 수, 운영기관 수, 가용/충전중/이상 충전기 수, 미처리 불편 제보 수 다중 JOIN 집계
     */
    public List<RegionDiagnosisDto> findAllRegionBaseStats() {
        String sql = """
            SELECT r.REGION_ID,
                   r.REGION_CODE,
                   r.REGION_NAME,
                   r.REGION_TYPE,
                   r.POPULATION,
                   COALESCE(st.STATION_CNT, 0)    AS STATION_CNT,
                   COALESCE(st.OPERATOR_CNT, 0)   AS OPERATOR_CNT,
                   COALESCE(ch.TOTAL_CHGER, 0)    AS TOTAL_CHGER,
                   COALESCE(ch.FAST_CHGER, 0)     AS FAST_CHGER,
                   COALESCE(ch.SLOW_CHGER, 0)     AS SLOW_CHGER,
                   COALESCE(ch.AVAIL_CHGER, 0)    AS AVAIL_CHGER,
                   COALESCE(ch.CHARGING_CHGER, 0) AS CHARGING_CHGER,
                   COALESCE(ch.ISSUE_CHGER, 0)    AS ISSUE_CHGER,
                   COALESCE(rp.OPEN_REPORTS, 0)   AS OPEN_REPORTS
              FROM EMMD_REGION r
              LEFT JOIN (
                    SELECT REGION_ID,
                           COUNT(*) AS STATION_CNT,
                           COUNT(DISTINCT BUSI_NM) AS OPERATOR_CNT
                      FROM CHARGING_STATION
                     GROUP BY REGION_ID
                   ) st ON r.REGION_ID = st.REGION_ID
              LEFT JOIN (
                    SELECT s.REGION_ID,
                           COUNT(c.CHARGER_PK) AS TOTAL_CHGER,
                           SUM(CASE WHEN c.SPEED_TYPE = 'FAST' THEN 1 ELSE 0 END) AS FAST_CHGER,
                           SUM(CASE WHEN c.SPEED_TYPE = 'SLOW' THEN 1 ELSE 0 END) AS SLOW_CHGER,
                           SUM(CASE WHEN c.CURRENT_STAT = '2' THEN 1 ELSE 0 END)  AS AVAIL_CHGER,
                           SUM(CASE WHEN c.CURRENT_STAT = '3' THEN 1 ELSE 0 END)  AS CHARGING_CHGER,
                           SUM(CASE WHEN c.CURRENT_STAT IN ('1', '4', '5') THEN 1 ELSE 0 END) AS ISSUE_CHGER
                      FROM CHARGING_STATION s
                      JOIN CHARGER c ON s.STATION_ID = c.STATION_ID
                     GROUP BY s.REGION_ID
                   ) ch ON r.REGION_ID = ch.REGION_ID
              LEFT JOIN (
                    SELECT s.REGION_ID,
                           SUM(CASE WHEN ir.STATUS <> 'RESOLVED' THEN 1 ELSE 0 END) AS OPEN_REPORTS
                      FROM CHARGING_STATION s
                      JOIN INCONVENIENCE_REPORT ir ON s.STATION_ID = ir.STATION_ID
                     GROUP BY s.REGION_ID
                   ) rp ON r.REGION_ID = rp.REGION_ID
             ORDER BY r.REGION_ID
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            RegionDiagnosisDto dto = new RegionDiagnosisDto();
            dto.setRegionId(rs.getLong("REGION_ID"));
            dto.setRegionCode(rs.getString("REGION_CODE"));
            dto.setRegionName(rs.getString("REGION_NAME"));
            dto.setRegionType(rs.getString("REGION_TYPE"));
            dto.setPopulation(rs.getInt("POPULATION"));
            dto.setStationCount(rs.getInt("STATION_CNT"));
            dto.setOperatorCount(rs.getInt("OPERATOR_CNT"));
            dto.setTotalChargers(rs.getInt("TOTAL_CHGER"));
            dto.setFastChargers(rs.getInt("FAST_CHGER"));
            dto.setSlowChargers(rs.getInt("SLOW_CHGER"));
            dto.setAvailableChargers(rs.getInt("AVAIL_CHGER"));
            dto.setChargingChargers(rs.getInt("CHARGING_CHGER"));
            dto.setIssueChargers(rs.getInt("ISSUE_CHGER"));
            dto.setOpenReportCount(rs.getInt("OPEN_REPORTS"));
            return dto;
        });
    }

    /**
     * 운영기관(사업자)별 충전소·충전기 분포 집계
     */
    public List<OperatorShareDto> findOperatorDistribution() {
        String sql = """
            SELECT s.BUSI_NM,
                   COUNT(DISTINCT s.STATION_ID) AS STATION_CNT,
                   COUNT(c.CHARGER_PK)          AS CHARGER_CNT,
                   SUM(CASE WHEN c.SPEED_TYPE = 'FAST' THEN 1 ELSE 0 END) AS FAST_CNT
              FROM CHARGING_STATION s
              LEFT JOIN CHARGER c ON s.STATION_ID = c.STATION_ID
             GROUP BY s.BUSI_NM
             ORDER BY CHARGER_CNT DESC, s.BUSI_NM ASC
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            OperatorShareDto dto = new OperatorShareDto();
            dto.setBusiNm(rs.getString("BUSI_NM"));
            dto.setStationCount(rs.getInt("STATION_CNT"));
            dto.setChargerCount(rs.getInt("CHARGER_CNT"));
            dto.setFastCount(rs.getInt("FAST_CNT"));
            return dto;
        });
    }
}
