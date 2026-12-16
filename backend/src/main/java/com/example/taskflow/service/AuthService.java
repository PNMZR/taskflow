package com.example.taskflow.service;

import com.example.taskflow.domain.Role;
import com.example.taskflow.domain.User;
import com.example.taskflow.dto.AuthRequest;
import com.example.taskflow.dto.AuthResponse;
import com.example.taskflow.exception.ApiException;
import com.example.taskflow.repository.UserRepository;
import com.example.taskflow.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    @Value("${app.jwt.expiration-minutes}") private long minutes;

    @Transactional
    public AuthResponse register(AuthRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new ApiException(400, "邮箱已注册");
        }
        User user = User.builder()
            .email(req.email())
            .password(passwordEncoder.encode(req.password()))
            .role(Role.USER).enabled(true).build();
        userRepository.save(user);
        return tokenFor(user.getEmail());
    }

    public AuthResponse login(AuthRequest req) {
        User user = userRepository.findByEmail(req.email())
            .orElseThrow(() -> new ApiException(401, "邮箱或密码错误"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new ApiException(401, "邮箱或密码错误");
        }
        return tokenFor(user.getEmail());
    }

    private AuthResponse tokenFor(String email) {
        return new AuthResponse(jwtService.generate(email), "Bearer", minutes);
    }
}