package com.samcheok.ev.dao;

import com.samcheok.ev.domain.ChargerStatusHistory;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * [팀원 A & B] 충전기 상태 이력 스냅샷 DAO
 */
@Repository
public class ChargerHistoryDao {

    private final JdbcTemplate jdbcTemplate;

    public ChargerHistoryDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ChargerStatusHistory> rowMapper = (rs, rowNum) -> {
        ChargerStatusHistory h = new ChargerStatusHistory();
        h.setHistoryId(rs.getLong("HISTORY_ID"));
        h.setChargerPk(rs.getLong("CHARGER_PK"));
        h.setChgerId(rs.getString("CHGER_ID"));
        h.setStatNm(rs.getString("STAT_NM"));
        h.setBatchId(rs.getLong("BATCH_ID"));
        h.setStatCode(rs.getString("STAT_CODE"));
        Timestamp ts = rs.getTimestamp("RECORDED_AT");
        if (ts != null) h.setRecordedAt(ts.toLocalDateTime());
        return h;
    };

    public void batchInsert(List<ChargerStatusHistory> historyList) {
        if (historyList == null || historyList.isEmpty()) return;
        String sql = "INSERT INTO CHARGER_STATUS_HISTORY (CHARGER_PK, BATCH_ID, STAT_CODE) VALUES (?, ?, ?)";
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ChargerStatusHistory h = historyList.get(i);
                ps.setLong(1, h.getChargerPk());
                ps.setLong(2, h.getBatchId());
                ps.setString(3, h.getStatCode());
            }

            @Override
            public int getBatchSize() {
                return historyList.size();
            }
        });
    }

    public List<ChargerStatusHistory> findRecentByStationId(Long stationId, int limit) {
        String sql = """
            SELECT h.HISTORY_ID, h.CHARGER_PK, c.CHGER_ID, s.STAT_NM, h.BATCH_ID, h.STAT_CODE, h.RECORDED_AT
              FROM CHARGER_STATUS_HISTORY h
              JOIN CHARGER c ON h.CHARGER_PK = c.CHARGER_PK
              JOIN CHARGING_STATION s ON c.STATION_ID = s.STATION_ID
             WHERE s.STATION_ID = ?
             ORDER BY h.HISTORY_ID DESC
            """;
        List<ChargerStatusHistory> list = jdbcTemplate.query(sql, rowMapper, stationId);
        return list.size() > limit ? list.subList(0, limit) : list;
    }

    public List<ChargerStatusHistory> findRecentAll(int limit) {
        String sql = """
            SELECT h.HISTORY_ID, h.CHARGER_PK, c.CHGER_ID, s.STAT_NM, h.BATCH_ID, h.STAT_CODE, h.RECORDED_AT
              FROM CHARGER_STATUS_HISTORY h
              JOIN CHARGER c ON h.CHARGER_PK = c.CHARGER_PK
              JOIN CHARGING_STATION s ON c.STATION_ID = s.STATION_ID
             ORDER BY h.HISTORY_ID DESC
            """;
        List<ChargerStatusHistory> list = jdbcTemplate.query(sql, rowMapper);
        return list.size() > limit ? list.subList(0, limit) : list;
    }

    public int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM CHARGER_STATUS_HISTORY", Integer.class);
        return count != null ? count : 0;
    }
}
