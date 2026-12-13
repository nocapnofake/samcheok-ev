package com.samcheok.ev.dao;

import com.samcheok.ev.domain.User;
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
 * [팀원 A - DB/인증/API 동기화] 사용자 계정 DAO
 */
@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> rowMapper = (rs, rowNum) -> {
        User u = new User();
        u.setUserId(rs.getLong("USER_ID"));
        u.setUsername(rs.getString("USERNAME"));
        u.setPasswordHash(rs.getString("PASSWORD_HASH"));
        u.setFullName(rs.getString("FULL_NAME"));
        u.setRole(rs.getString("ROLE"));
        u.setTeamPart(rs.getString("TEAM_PART"));
        Timestamp ts = rs.getTimestamp("CREATED_AT");
        if (ts != null) {
            u.setCreatedAt(ts.toLocalDateTime());
        }
        return u;
    };

    public Optional<User> findByUsername(String username) {
        List<User> list = jdbcTemplate.query(
                "SELECT USER_ID, USERNAME, PASSWORD_HASH, FULL_NAME, ROLE, TEAM_PART, CREATED_AT FROM USERS WHERE USERNAME = ?",
                rowMapper, username
        );
        return list.stream().findFirst();
    }

    public Long save(User user) {
        String sql = "INSERT INTO USERS (USERNAME, PASSWORD_HASH, FULL_NAME, ROLE, TEAM_PART) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"USER_ID"});
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getTeamPart());
            return ps;
        }, keyHolder);
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : null;
    }

    public void updatePasswordHash(Long userId, String encodedPassword) {
        jdbcTemplate.update("UPDATE USERS SET PASSWORD_HASH = ? WHERE USER_ID = ?", encodedPassword, userId);
    }
}
