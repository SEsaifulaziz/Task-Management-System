package com.devsaif.task.management.service;


import com.devsaif.task.management.dto.AuthResponse;
import com.devsaif.task.management.dto.LoginRequest;
import com.devsaif.task.management.dto.RegisterRequest;
import com.devsaif.task.management.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
