package com.decisiontracker.service;

import com.decisiontracker.dto.auth.AuthResponse;
import com.decisiontracker.dto.auth.LoginRequest;
import com.decisiontracker.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
