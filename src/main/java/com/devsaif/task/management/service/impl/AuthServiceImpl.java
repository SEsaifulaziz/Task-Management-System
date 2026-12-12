package com.devsaif.task.management.service.impl;

import com.devsaif.task.management.dto.AuthResponse;
import com.devsaif.task.management.dto.LoginRequest;
import com.devsaif.task.management.dto.RegisterRequest;
import com.devsaif.task.management.dto.UserResponse;
import com.devsaif.task.management.entity.UserEntity;
import com.devsaif.task.management.exception.EmailAlreadyExistsException;
import com.devsaif.task.management.exception.InvalidCredentialsException;
import com.devsaif.task.management.exception.ResourceNotFoundException;
import com.devsaif.task.management.mapper.UserMapper;
import com.devsaif.task.management.repository.UserRepository;
import com.devsaif.task.management.service.AuthService;
import com.devsaif.task.management.service.JwtTokenService;
import org.apache.catalina.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid email or password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;
    private final UserMapper userMapper;

    //Compared against when the email is unknown, so a missing account takes about as long as a wrong password
    private final String dummyHash;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenService tokenService,
                           UserMapper userMapper) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.userMapper = userMapper;
        this.dummyHash = passwordEncoder.encode("taskflow-dummy-password");
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        String email = normalize(request.email());

        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistsException("Email already exists");
        }

        UserEntity user = UserEntity.builder()
                .name(request.name().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();

        try {
            return userMapper.toResponse(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

    }

    @Override
    public AuthResponse login(LoginRequest request) {
        String email = normalize(request.email());

        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Email does not exists"));

        if (user == null) {
            passwordEncoder.matches(request.password(), dummyHash);
            throw new InvalidCredentialsException(INVALID_CREDENTIALS);
        }

        if(!passwordEncoder.matches(request.password(), user.getPasswordHash()) || !user.isEnabled()) {
            throw new InvalidCredentialsException(INVALID_CREDENTIALS);
        }

        return new AuthResponse(
                tokenService.generateToken(user),
                "Bearer",
                tokenService.getExpiresInSeconds()
        );
    }

    private String normalize(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
