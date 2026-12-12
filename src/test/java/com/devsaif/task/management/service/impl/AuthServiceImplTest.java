package com.devsaif.task.management.service.impl;

import com.devsaif.task.management.dto.AuthResponse;
import com.devsaif.task.management.dto.LoginRequest;
import com.devsaif.task.management.dto.RegisterRequest;
import com.devsaif.task.management.dto.UserResponse;
import com.devsaif.task.management.entity.PlatformRole;
import com.devsaif.task.management.entity.UserEntity;
import com.devsaif.task.management.exception.EmailAlreadyExistsException;
import com.devsaif.task.management.exception.InvalidCredentialsException;
import com.devsaif.task.management.exception.ResourceNotFoundException;
import com.devsaif.task.management.mapper.UserMapper;
import com.devsaif.task.management.repository.UserRepository;
import com.devsaif.task.management.service.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.InvalidClassException;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenService tokenService;

    @Mock
    private UserMapper userMapper;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder, tokenService, userMapper);
    }

    private UserEntity savedUser(boolean enabled) {
        return UserEntity.builder()
                .id(1L)
                .name("Ali")
                .email("ali@example.com")
                .passwordHash(passwordEncoder.encode("secret123"))
                .enabled(enabled)
                .build();
    }

    @Test
    void shouldRegisterUserWithHashedPasswordAndNormalizedEmail() {
        RegisterRequest request = new RegisterRequest("  Ali", "ALi@example.com", "Secret123");
        UserResponse expected = new UserResponse(1L, "Ali", "ali@example.com",
                PlatformRole.ROLE_USER, LocalDateTime.now());

        when(userRepository.existsByEmail("ali@example.com")).thenReturn(false);
        when(userRepository.saveAndFlush(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userMapper.toResponse(any(UserEntity.class))).thenReturn(expected);

        UserResponse response = authService.register(request);

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).saveAndFlush(captor.capture());
        UserEntity stored = captor.getValue();

        assertEquals(expected, response);
        assertEquals("Ali", stored.getName());
        assertEquals("ali@example.com", stored.getEmail());
        assertNotEquals("Secret123", stored.getPasswordHash());
        assertTrue(passwordEncoder.matches("Secret123", stored.getPasswordHash()));
    }

    @Test
    void shouldRejectRegistrationWhenEmailExists(){
        when(userRepository.existsByEmail("ali@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> authService.register(new RegisterRequest("Ali", "Ali@example.com", "secret123")));

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldRejectRegistrationWhenUniqueIndexFiresAfterTheCheck() {

        when(userRepository.existsByEmail("ali@example.com")).thenReturn(false);
        when(userRepository.saveAndFlush(any(UserEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThrows(EmailAlreadyExistsException.class,
                () -> authService.register(new RegisterRequest("Ali", "ali@example.com", "secret123")));
    }

    @Test
    void shouldReturnTokenOnSuccessfulLogin() {
        UserEntity user = savedUser(true);

        when(userRepository.findByEmail("ali@example.com")).thenReturn(Optional.of(user));
        when(tokenService.generateToken(user)).thenReturn("jwt-token");
        when(tokenService.getExpiresInSeconds()).thenReturn(3600L);

        AuthResponse response = authService.login(new LoginRequest("ali@example.com", "secret123"));

        assertEquals("jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresInSeconds());
    }

    @Test
    void shouldRejectLoginWithWrongPassword() {
        when(userRepository.findByEmail("ali@example.com")).thenReturn(Optional.of(savedUser(true)));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("ali@example.com", "pass")));

        verify(tokenService, never()).generateToken(any());
    }

    @Test
    void shouldRejectLoginForUnknownEmail() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> authService.login(new LoginRequest("nobody@example.com", "secret123")));

        verify(tokenService, never()).generateToken(any());
    }

    @Test
    void shouldRejectLoginForDisabledAccount() {
        when(userRepository.findByEmail("ali@example.com")).thenReturn(Optional.of(savedUser(false)));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("ali@example.com", "secret123")));

    }
}
