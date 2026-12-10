package com.careercompass.service;

import org.springframework.web.multipart.MultipartFile;

import com.careercompass.model.Resume;

public interface ResumeUploadService {
    Resume upload(Long userId, MultipartFile file);
}