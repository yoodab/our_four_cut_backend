package com.ourfourcut.admin;

import com.ourfourcut.config.AppProperties;
import com.ourfourcut.user.User;
import com.ourfourcut.user.UserRepository;
import com.ourfourcut.user.UserRole;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 앱 시작 시 초기 ADMIN 계정을 자동으로 보장합니다.
 * - app.admin.username / app.admin.password 값이 비어있으면 동작하지 않습니다.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrap(AppProperties appProperties, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.appProperties = appProperties;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AppProperties.Admin admin = appProperties.admin();
        if (admin == null) return;

        String username = admin.username() == null ? null : admin.username().trim();
        String password = admin.password();
        if (username == null || username.isBlank() || password == null || password.isBlank()) return;

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            User created = new User();
            created.setUsername(username);
            created.setPasswordHash(passwordEncoder.encode(password));
            created.setRole(UserRole.ADMIN);
            created.setApproved(true);
            userRepository.save(created);
            return;
        }

        // 이미 존재하면 ADMIN/승인 상태를 보장 + 비밀번호가 다르면 갱신
        boolean changed = false;
        if (user.getRole() != UserRole.ADMIN) {
            user.setRole(UserRole.ADMIN);
            changed = true;
        }
        if (!user.isApproved()) {
            user.setApproved(true);
            changed = true;
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            user.setPasswordHash(passwordEncoder.encode(password));
            changed = true;
        }
        if (changed) userRepository.save(user);
    }
}

