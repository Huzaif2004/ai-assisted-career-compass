package com.careercompass.service;

import com.careercompass.dto.request.LoginRequest;
import com.careercompass.dto.request.RegisterRequest;
import com.careercompass.dto.response.AuthResponse;

public interface UserService {

    void registerUser(RegisterRequest request);

    AuthResponse loginUser(LoginRequest request);

    AuthResponse refresh(String refreshToken);

    void logout(String accessToken, String refreshToken);
}
