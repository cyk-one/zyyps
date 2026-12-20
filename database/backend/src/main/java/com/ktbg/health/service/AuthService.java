package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.dto.AuthResponse;
import com.ktbg.health.model.dto.LoginRequest;
import com.ktbg.health.model.dto.RegisterRequest;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.enums.UserRole;
import com.ktbg.health.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private static final long TOKEN_TTL_SECONDS = 12 * 60 * 60;

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final Map<String, TokenEntry> tokenStore = new ConcurrentHashMap<>();

    public AuthService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private record TokenEntry(Long userId, Instant createdAt) {
        boolean expired() {
            return Instant.now().isAfter(createdAt.plusSeconds(TOKEN_TTL_SECONDS));
        }
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("用户名已存在");
        }
        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName());
        user.setPhone(request.phone());
        user.setRole(UserRole.USER);
        userRepository.save(user);
        return issueToken(user);
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));
        if (!Boolean.TRUE.equals(user.getEnabled()) || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return issueToken(user);
    }

    public AppUser resolveUser(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authorizationHeader.substring("Bearer ".length()).trim();
        TokenEntry entry = tokenStore.get(token);
        if (entry == null) {
            return null;
        }
        if (entry.expired()) {
            tokenStore.remove(token);
            return null;
        }
        return userRepository.findById(entry.userId())
                .filter(user -> Boolean.TRUE.equals(user.getEnabled()))
                .orElse(null);
    }

    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return;
        }
        tokenStore.remove(authorizationHeader.substring("Bearer ".length()).trim());
    }

    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    private AuthResponse issueToken(AppUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.put(token, new TokenEntry(user.getId(), Instant.now()));
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getRealName(), user.getRole());
    }
}

