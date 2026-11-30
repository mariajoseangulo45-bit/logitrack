package com.logitrack.service;

import com.logitrack.auth.LoginRequest;
import com.logitrack.auth.LoginResponse;
import com.logitrack.auth.RegisterRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse register(RegisterRequest request);
}
