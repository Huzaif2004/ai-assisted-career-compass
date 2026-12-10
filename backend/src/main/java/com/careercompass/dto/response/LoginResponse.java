package com.careercompass.dto.response;

public record LoginResponse(
    String jwtToken,
    String email,
    String name
) {

    
}
