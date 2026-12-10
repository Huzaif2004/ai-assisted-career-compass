package com.careercompass.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.careercompass.dto.response.ResumeResponse;
import com.careercompass.exceptions.InvalidTokenException;
import com.careercompass.model.Resume;
import com.careercompass.service.ResumeUploadService;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeUploadService uploadService;

    public ResumeController(ResumeUploadService uploadService) {
        this.uploadService = uploadService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeResponse> upload(@RequestParam("file") MultipartFile file,
            Authentication auth) {
        Resume resume = uploadService.upload(currentUserId(auth), file);
        return ResponseEntity.ok(ResumeResponse.from(resume));
    }

    private Long currentUserId(Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            throw new InvalidTokenException("User is not authenticated");
        }
        if (auth.getPrincipal() instanceof String subject) {
            return Long.parseLong(subject);
        }
        throw new IllegalStateException("Unexpected principal type: " + auth.getPrincipal().getClass().getName());
    }

}