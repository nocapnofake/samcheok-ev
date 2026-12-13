package com.samcheok.ev.dao;

import com.samcheok.ev.domain.ChargingStation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * [팀원 B - 충전소 조회·검색 리드] 충전소 CRUD 및 4조건 복합 검색 DAO
 */
@Repository
public class StationDao {

    private final JdbcTemplate jdbcTemplate;

    public StationDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ChargingStation> rowMapper = (rs, rowNum) -> {
        ChargingStation s = new ChargingStation();
        s.setStationId(rs.getLong("STATION_ID"));
        s.setStatId(rs.getString("STAT_ID"));
        s.setRegionId(rs.getLong("REGION_ID"));
        s.setRegionName(rs.getString("REGION_NAME"));
        s.setStatNm(rs.getString("STAT_NM"));
        s.setAddr(rs.getString("ADDR"));
        double lat = rs.getDouble("LAT");
        if (!rs.wasNull()) s.setLat(lat);
        double lng = rs.getDouble("LNG");
        if (!rs.wasNull()) s.setLng(lng);
        s.setBusiId(rs.getString("BUSI_ID"));
        s.setBusiNm(rs.getString("BUSI_NM"));
        s.setUseTime(rs.getString("USE_TIME"));
        s.setParkingFree(rs.getString("PARKING_FREE"));
        s.setLimitYn(rs.getString("LIMIT_YN"));
        s.setLimitDetail(rs.getString("LIMIT_DETAIL"));
        Timestamp ts = rs.getTimestamp("UPDATED_AT");
        if (ts != null) s.setUpdatedAt(ts.toLocalDateTime());
        s.setTotalChargers(rs.getInt("TOTAL_CHGER"));
        s.setFastChargers(rs.getInt("FAST_CHGER"));
        s.setSlowChargers(rs.getInt("SLOW_CHGER"));
        s.setAvailableChargers(rs.getInt("AVAIL_CHGER"));
        s.setBrokenChargers(rs.getInt("BROKEN_CHGER"));
        return s;
    };

    private static final String BASE_SELECT = """
        SELECT s.*,
               r.REGION_NAME,
               COALESCE(c.TOTAL_CHGER, 0)  AS TOTAL_CHGER,
               COALESCE(c.FAST_CHGER, 0)   AS FAST_CHGER,
               COALESCE(c.SLOW_CHGER, 0)   AS SLOW_CHGER,
               COALESCE(c.AVAIL_CHGER, 0)  AS AVAIL_CHGER,
               COALESCE(c.BROKEN_CHGER, 0) AS BROKEN_CHGER
          FROM CHARGING_STATION s
          JOIN EMMD_REGION r ON s.REGION_ID = r.REGION_ID
          LEFT JOIN (
                SELECT STATION_ID,
                       COUNT(*) AS TOTAL_CHGER,
                       SUM(CASE WHEN SPEED_TYPE = 'FAST' THEN 1 ELSE 0 END) AS FAST_CHGER,
                       SUM(CASE WHEN SPEED_TYPE = 'SLOW' THEN 1 ELSE 0 END) AS SLOW_CHGER,
                       SUM(CASE WHEN CURRENT_STAT = '2' THEN 1 ELSE 0 END)  AS AVAIL_CHGER,
                       SUM(CASE WHEN CURRENT_STAT IN ('1', '4', '5') THEN 1 ELSE 0 END) AS BROKEN_CHGER
                  FROM CHARGER
                 GROUP BY STATION_ID
               ) c ON s.STATION_ID = c.STATION_ID
        """;

    /**
     * 4조건 복합 검색: 읍면동(regionId), 운영기관(busiNm), 급속·완속(speedType), 이용 제한 여부(limitYn) + 키워드
     */
    public List<ChargingStation> search(Long regionId, String busiNm, String speedType, String limitYn, String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (regionId != null) {
            sql.append(" AND s.REGION_ID = ?");
            params.add(regionId);
        }
        if (busiNm != null && !busiNm.isBlank() && !"ALL".equalsIgnoreCase(busiNm)) {
            sql.append(" AND s.BUSI_NM = ?");
            params.add(busiNm.trim());
        }
        if ("FAST".equalsIgnoreCase(speedType)) {
            sql.append(" AND COALESCE(c.FAST_CHGER, 0) > 0");
        } else if ("SLOW".equalsIgnoreCase(speedType)) {
            sql.append(" AND COALESCE(c.SLOW_CHGER, 0) > 0");
        }
        if ("Y".equalsIgnoreCase(limitYn) || "N".equalsIgnoreCase(limitYn)) {
            sql.append(" AND s.LIMIT_YN = ?");
            params.add(limitYn.toUpperCase());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(s.STAT_NM) LIKE ? OR LOWER(s.ADDR) LIKE ? OR LOWER(s.STAT_ID) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }

        sql.append(" ORDER BY r.REGION_ID ASC, s.STATION_ID ASC");
        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray());
    }

    public Optional<ChargingStation> findById(Long stationId) {
        List<ChargingStation> list = jdbcTemplate.query(
                BASE_SELECT + " WHERE s.STATION_ID = ?", rowMapper, stationId
        );
        return list.stream().findFirst();
    }

    public Optional<ChargingStation> findByStatId(String statId) {
        List<ChargingStation> list = jdbcTemplate.query(
                BASE_SELECT + " WHERE s.STAT_ID = ?", rowMapper, statId
        );
        return list.stream().findFirst();
    }

    public List<String> findDistinctOperators() {
        return jdbcTemplate.queryForList("SELECT DISTINCT BUSI_NM FROM CHARGING_STATION ORDER BY BUSI_NM", String.class);
    }

    public Long save(ChargingStation s) {
        String sql = """
            INSERT INTO CHARGING_STATION
            (STAT_ID, REGION_ID, STAT_NM, ADDR, LAT, LNG, BUSI_ID, BUSI_NM, USE_TIME, PARKING_FREE, LIMIT_YN, LIMIT_DETAIL, UPDATED_AT)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"STATION_ID"});
            ps.setString(1, s.getStatId());
            ps.setLong(2, s.getRegionId());
            ps.setString(3, s.getStatNm());
            ps.setString(4, s.getAddr());
            if (s.getLat() != null) ps.setDouble(5, s.getLat()); else ps.setNull(5, java.sql.Types.DOUBLE);
            if (s.getLng() != null) ps.setDouble(6, s.getLng()); else ps.setNull(6, java.sql.Types.DOUBLE);
            ps.setString(7, s.getBusiId());
            ps.setString(8, s.getBusiNm());
            ps.setString(9, s.getUseTime() != null ? s.getUseTime() : "24시간 이용가능");
            ps.setString(10, "N".equalsIgnoreCase(s.getParkingFree()) ? "N" : "Y");
            ps.setString(11, "Y".equalsIgnoreCase(s.getLimitYn()) ? "Y" : "N");
            ps.setString(12, s.getLimitDetail() != null ? s.getLimitDetail() : "");
            return ps;
        }, keyHolder);
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : null;
    }

    public void updateFromSync(Long stationId, ChargingStation s) {
        String sql = """
            UPDATE CHARGING_STATION
               SET REGION_ID = ?, STAT_NM = ?, ADDR = ?, LAT = ?, LNG = ?,
                   BUSI_ID = ?, BUSI_NM = ?, USE_TIME = ?, PARKING_FREE = ?, LIMIT_YN = ?, LIMIT_DETAIL = ?,
                   UPDATED_AT = CURRENT_TIMESTAMP
             WHERE STATION_ID = ?
            """;
        jdbcTemplate.update(sql,
                s.getRegionId(), s.getStatNm(), s.getAddr(), s.getLat(), s.getLng(),
                s.getBusiId(), s.getBusiNm(), s.getUseTime(),
                "N".equalsIgnoreCase(s.getParkingFree()) ? "N" : "Y",
                "Y".equalsIgnoreCase(s.getLimitYn()) ? "Y" : "N",
                s.getLimitDetail() != null ? s.getLimitDetail() : "",
                stationId
        );
    }
}
