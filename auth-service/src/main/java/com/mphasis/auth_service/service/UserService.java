package com.mphasis.auth_service.service;

import com.mphasis.auth_service.dto.LoginRequest;
import com.mphasis.auth_service.dto.LoginResponse;
import com.mphasis.auth_service.dto.RegisterRequest;
import com.mphasis.auth_service.dto.RegisterResponse;

public interface  UserService {
    RegisterResponse registerUser(RegisterRequest registerRequest);
    LoginResponse loginUser(LoginRequest loginRequest);
}
