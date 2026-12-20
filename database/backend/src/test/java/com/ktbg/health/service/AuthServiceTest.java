package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.dto.AuthResponse;
import com.ktbg.health.model.dto.LoginRequest;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.enums.UserRole;
import com.ktbg.health.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private AppUserRepository userRepository;
    private AuthService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(AppUserRepository.class);
        service = new AuthService(userRepository);
    }

    private AppUser enabledUser() {
        AppUser user = new AppUser();
        user.setId(1L);
        user.setUsername("tester");
        user.setPasswordHash(service.encodePassword("secret123"));
        user.setEnabled(true);
        user.setRole(UserRole.USER);
        return user;
    }

    @Test
    void loginIssuesResolvableToken() {
        AppUser user = enabledUser();
        when(userRepository.findByUsername("tester")).thenReturn(Optional.of(user));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        AuthResponse response = service.login(new LoginRequest("tester", "secret123"));

        assertNotNull(response.token());
        assertEquals(user, service.resolveUser("Bearer " + response.token()));
    }

    @Test
    void rejectsWrongPassword() {
        AppUser user = enabledUser();
        when(userRepository.findByUsername("tester")).thenReturn(Optional.of(user));

        assertThrows(BusinessException.class,
                () -> service.login(new LoginRequest("tester", "wrong-password")));
    }

    @Test
    void logoutRevokesToken() {
        AppUser user = enabledUser();
        when(userRepository.findByUsername("tester")).thenReturn(Optional.of(user));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        AuthResponse response = service.login(new LoginRequest("tester", "secret123"));
        String header = "Bearer " + response.token();
        assertEquals(user, service.resolveUser(header));

        service.logout(header);

        assertNull(service.resolveUser(header));
    }

    @Test
    void rejectsMalformedOrMissingAuthorization() {
        assertNull(service.resolveUser(null));
        assertNull(service.resolveUser("Basic abc"));
        assertNull(service.resolveUser("Bearer unknown-token"));
    }
}
