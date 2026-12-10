package com.careercompass.dto.response;

public record AuthResponse(LoginResponse loginResponse, String refreshToken) {}