package com.samcheok.ev.service;

import com.samcheok.ev.dao.UserDao;
import com.samcheok.ev.domain.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * [팀원 A - 인증/보안] 회원가입·로그인 BCrypt 서비스
 */
@Service
public class AuthService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    public User authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("아이디와 비밀번호를 모두 입력해 주세요.");
        }
        User user = userDao.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 아이디이거나 비밀번호가 일치하지 않습니다."));
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("존재하지 않는 아이디이거나 비밀번호가 일치하지 않습니다.");
        }
        return user;
    }

    @Transactional
    public User register(String username, String rawPassword, String fullName, String teamPart) {
        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("아이디는 3자 이상 입력해 주세요.");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new IllegalArgumentException("비밀번호는 4자 이상 입력해 주세요.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("이름을 입력해 주세요.");
        }
        if (userDao.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다: " + username.trim());
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName.trim());
        user.setRole("MEMBER");
        user.setTeamPart(teamPart != null ? teamPart.trim() : "일반 회원");
        Long id = userDao.save(user);
        user.setUserId(id);
        return user;
    }
}
