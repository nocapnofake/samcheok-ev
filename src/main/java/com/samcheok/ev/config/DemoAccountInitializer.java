package com.samcheok.ev.config;

import com.samcheok.ev.dao.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DemoAccountInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoAccountInitializer.class);

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public DemoAccountInitializer(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Map<String, String> demoPasswords = Map.of(
                "admin", "admin1234",
                "member1", "user1234",
                "member2", "user1234",
                "member3", "user1234"
        );
        demoPasswords.forEach((username, rawPw) ->
                userDao.findByUsername(username).ifPresent(user -> {
                    if ("INIT_PENDING".equals(user.getPasswordHash())) {
                        userDao.updatePasswordHash(user.getUserId(), passwordEncoder.encode(rawPw));
                    }
                })
        );
        log.info("SamcheokEV 4인 팀 시연 계정 초기화 완료 (admin/admin1234, member1~3/user1234)");
    }
}
