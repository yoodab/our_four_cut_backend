package com.ourfourcut.auth;

import com.ourfourcut.auth.dto.AuthLoginRequest;
import com.ourfourcut.auth.dto.AuthRegisterRequest;
import com.ourfourcut.auth.dto.AuthResponse;
import com.ourfourcut.auth.exception.AccountNotApprovedException;
import com.ourfourcut.auth.exception.BadCredentialsException;
import com.ourfourcut.auth.exception.DuplicateUsernameException;
import com.ourfourcut.auth.exception.UserNotFoundException;
import com.ourfourcut.auth.jwt.JwtService;
import com.ourfourcut.user.User;
import com.ourfourcut.user.UserRepository;
import com.ourfourcut.user.UserRole;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(AuthRegisterRequest request) {
        String username = safeTrim(request.username());
        String password = request.password();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("username/password는 필수입니다.");
        }

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException("이미 존재하는 아이디입니다.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.USER);
        user.setApproved(false); // 관리자 승인 전까지 로그인 불가

        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthLoginRequest request) {
        String username = safeTrim(request.username());
        String password = request.password();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        if (!user.isApproved()) {
            throw new AccountNotApprovedException("관리자 승인 후 로그인할 수 있습니다.");
        }

        String token = jwtService.generateToken(
                user.getUsername(),
                Map.of("role", user.getRole().name())
        );

        return new AuthResponse(token, "Bearer", user.getUsername(), user.getRole().name());
    }

    private String safeTrim(String s) {
        return s == null ? null : s.trim();
    }
}

