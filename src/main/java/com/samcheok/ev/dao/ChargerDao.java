package com.samcheok.ev.dao;

import com.samcheok.ev.domain.Charger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * [팀원 B] 개별 충전기 DAO (충전소 1:N 충전기)
 */
@Repository
public class ChargerDao {

    private final JdbcTemplate jdbcTemplate;

    public ChargerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Charger> rowMapper = (rs, rowNum) -> {
        Charger c = new Charger();
        c.setChargerPk(rs.getLong("CHARGER_PK"));
        c.setStationId(rs.getLong("STATION_ID"));
        c.setChgerId(rs.getString("CHGER_ID"));
        c.setChgerType(rs.getString("CHGER_TYPE"));
        c.setSpeedType(rs.getString("SPEED_TYPE"));
        c.setOutputKw(rs.getInt("OUTPUT_KW"));
        c.setCurrentStat(rs.getString("CURRENT_STAT"));
        c.setStatUpdDt(rs.getString("STAT_UPD_DT"));
        Timestamp ts = rs.getTimestamp("UPDATED_AT");
        if (ts != null) c.setUpdatedAt(ts.toLocalDateTime());
        return c;
    };

    public List<Charger> findByStationId(Long stationId) {
        return jdbcTemplate.query(
                "SELECT * FROM CHARGER WHERE STATION_ID = ? ORDER BY CHGER_ID ASC",
                rowMapper, stationId
        );
    }

    public Optional<Charger> findByStationAndChgerId(Long stationId, String chgerId) {
        List<Charger> list = jdbcTemplate.query(
                "SELECT * FROM CHARGER WHERE STATION_ID = ? AND CHGER_ID = ?",
                rowMapper, stationId, chgerId
        );
        return list.stream().findFirst();
    }

    public Long save(Charger c) {
        String sql = """
            INSERT INTO CHARGER (STATION_ID, CHGER_ID, CHGER_TYPE, SPEED_TYPE, OUTPUT_KW, CURRENT_STAT, STAT_UPD_DT, UPDATED_AT)
            VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"CHARGER_PK"});
            ps.setLong(1, c.getStationId());
            ps.setString(2, c.getChgerId());
            ps.setString(3, c.getChgerType());
            ps.setString(4, c.getSpeedType());
            ps.setInt(5, c.getOutputKw());
            ps.setString(6, c.getCurrentStat());
            ps.setString(7, c.getStatUpdDt());
            return ps;
        }, keyHolder);
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : null;
    }

    public void updateFromSync(Long chargerPk, Charger c) {
        String sql = """
            UPDATE CHARGER
               SET CHGER_TYPE = ?, SPEED_TYPE = ?, OUTPUT_KW = ?, CURRENT_STAT = ?, STAT_UPD_DT = ?, UPDATED_AT = CURRENT_TIMESTAMP
             WHERE CHARGER_PK = ?
            """;
        jdbcTemplate.update(sql,
                c.getChgerType(), c.getSpeedType(), c.getOutputKw(),
                c.getCurrentStat(), c.getStatUpdDt(), chargerPk
        );
    }
}
