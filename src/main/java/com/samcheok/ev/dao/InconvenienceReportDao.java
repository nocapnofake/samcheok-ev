package com.samcheok.ev.dao;

import com.samcheok.ev.domain.InconvenienceReport;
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
 * [팀원 D - 불편 제보/UI/QA 리드] 불편 제보 CRUD DAO
 */
@Repository
public class InconvenienceReportDao {

    private final JdbcTemplate jdbcTemplate;

    public InconvenienceReportDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<InconvenienceReport> rowMapper = (rs, rowNum) -> {
        InconvenienceReport r = new InconvenienceReport();
        r.setReportId(rs.getLong("REPORT_ID"));
        r.setStationId(rs.getLong("STATION_ID"));
        r.setStationName(rs.getString("STAT_NM"));
        r.setRegionName(rs.getString("REGION_NAME"));
        r.setUserId(rs.getLong("USER_ID"));
        r.setAuthorName(rs.getString("FULL_NAME"));
        r.setAuthorUsername(rs.getString("USERNAME"));
        r.setCategory(rs.getString("CATEGORY"));
        r.setTitle(rs.getString("TITLE"));
        r.setContent(rs.getString("CONTENT"));
        r.setStatus(rs.getString("STATUS"));
        r.setAdminReply(rs.getString("ADMIN_REPLY"));
        Timestamp c = rs.getTimestamp("CREATED_AT");
        if (c != null) r.setCreatedAt(c.toLocalDateTime());
        Timestamp u = rs.getTimestamp("UPDATED_AT");
        if (u != null) r.setUpdatedAt(u.toLocalDateTime());
        return r;
    };

    private static final String BASE_SELECT = """
        SELECT ir.*, s.STAT_NM, reg.REGION_NAME, u.FULL_NAME, u.USERNAME
          FROM INCONVENIENCE_REPORT ir
          JOIN CHARGING_STATION s ON ir.STATION_ID = s.STATION_ID
          JOIN EMMD_REGION reg ON s.REGION_ID = reg.REGION_ID
          JOIN USERS u ON ir.USER_ID = u.USER_ID
        """;

    public List<InconvenienceReport> search(Long regionId, Long stationId, String category, String status, String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (regionId != null) {
            sql.append(" AND s.REGION_ID = ?");
            params.add(regionId);
        }
        if (stationId != null) {
            sql.append(" AND ir.STATION_ID = ?");
            params.add(stationId);
        }
        if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
            sql.append(" AND ir.CATEGORY = ?");
            params.add(category);
        }
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            sql.append(" AND ir.STATUS = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(ir.TITLE) LIKE ? OR LOWER(ir.CONTENT) LIKE ? OR LOWER(s.STAT_NM) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY ir.REPORT_ID DESC");
        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray());
    }

    public Optional<InconvenienceReport> findById(Long reportId) {
        List<InconvenienceReport> list = jdbcTemplate.query(
                BASE_SELECT + " WHERE ir.REPORT_ID = ?", rowMapper, reportId
        );
        return list.stream().findFirst();
    }

    public Long save(InconvenienceReport report) {
        String sql = """
            INSERT INTO INCONVENIENCE_REPORT (STATION_ID, USER_ID, CATEGORY, TITLE, CONTENT, STATUS, ADMIN_REPLY)
            VALUES (?, ?, ?, ?, ?, 'RECEIVED', '')
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"REPORT_ID"});
            ps.setLong(1, report.getStationId());
            ps.setLong(2, report.getUserId());
            ps.setString(3, report.getCategory());
            ps.setString(4, report.getTitle());
            ps.setString(5, report.getContent());
            return ps;
        }, keyHolder);
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : null;
    }

    public void updateContent(Long reportId, Long stationId, String category, String title, String content) {
        String sql = """
            UPDATE INCONVENIENCE_REPORT
               SET STATION_ID = ?, CATEGORY = ?, TITLE = ?, CONTENT = ?, UPDATED_AT = CURRENT_TIMESTAMP
             WHERE REPORT_ID = ?
            """;
        jdbcTemplate.update(sql, stationId, category, title, content, reportId);
    }

    public void updateStatus(Long reportId, String status, String adminReply) {
        String sql = """
            UPDATE INCONVENIENCE_REPORT
               SET STATUS = ?, ADMIN_REPLY = ?, UPDATED_AT = CURRENT_TIMESTAMP
             WHERE REPORT_ID = ?
            """;
        jdbcTemplate.update(sql, status, adminReply != null ? adminReply : "", reportId);
    }

    public void deleteById(Long reportId) {
        jdbcTemplate.update("DELETE FROM INCONVENIENCE_REPORT WHERE REPORT_ID = ?", reportId);
    }
}
