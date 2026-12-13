package com.samcheok.ev.dao;

import com.samcheok.ev.domain.SyncBatchLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;

/**
 * [팀원 A] 관리자 API 현황 동기화 배치 로그 DAO
 */
@Repository
public class SyncBatchDao {

    private final JdbcTemplate jdbcTemplate;

    public SyncBatchDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<SyncBatchLog> rowMapper = (rs, rowNum) -> {
        SyncBatchLog b = new SyncBatchLog();
        b.setBatchId(rs.getLong("BATCH_ID"));
        b.setTriggeredBy(rs.getLong("TRIGGERED_BY"));
        b.setTriggeredByName(rs.getString("FULL_NAME"));
        b.setSyncMode(rs.getString("SYNC_MODE"));
        b.setFetchedCount(rs.getInt("FETCHED_COUNT"));
        b.setStationCount(rs.getInt("STATION_COUNT"));
        b.setChargerCount(rs.getInt("CHARGER_COUNT"));
        b.setStatus(rs.getString("STATUS"));
        b.setMessage(rs.getString("MESSAGE"));
        Timestamp ts = rs.getTimestamp("SYNCED_AT");
        if (ts != null) b.setSyncedAt(ts.toLocalDateTime());
        return b;
    };

    public List<SyncBatchLog> findRecent(int limit) {
        String sql = """
            SELECT b.*, u.FULL_NAME
              FROM SYNC_BATCH_LOG b
              JOIN USERS u ON b.TRIGGERED_BY = u.USER_ID
             ORDER BY b.BATCH_ID DESC
            """;
        List<SyncBatchLog> list = jdbcTemplate.query(sql, rowMapper);
        return list.size() > limit ? list.subList(0, limit) : list;
    }

    public Long save(SyncBatchLog log) {
        String sql = """
            INSERT INTO SYNC_BATCH_LOG
            (TRIGGERED_BY, SYNC_MODE, FETCHED_COUNT, STATION_COUNT, CHARGER_COUNT, STATUS, MESSAGE)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"BATCH_ID"});
            ps.setLong(1, log.getTriggeredBy());
            ps.setString(2, log.getSyncMode());
            ps.setInt(3, log.getFetchedCount());
            ps.setInt(4, log.getStationCount());
            ps.setInt(5, log.getChargerCount());
            ps.setString(6, log.getStatus());
            ps.setString(7, log.getMessage());
            return ps;
        }, keyHolder);
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : null;
    }
}
