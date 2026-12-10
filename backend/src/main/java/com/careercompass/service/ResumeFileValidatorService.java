package com.careercompass.service;

import org.springframework.web.multipart.MultipartFile;

import com.careercompass.dto.response.ValidatedFileResponse;

public interface ResumeFileValidatorService {
    public ValidatedFileResponse validate(MultipartFile file);

    
}
