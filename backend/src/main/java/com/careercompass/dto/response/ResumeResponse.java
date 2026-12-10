package com.careercompass.dto.response;

import com.careercompass.enums.ResumeStatus;
import com.careercompass.model.Resume;

public record ResumeResponse(Long id, ResumeStatus status, String failureReason) {

    public static ResumeResponse from(Resume r) {
        return new ResumeResponse(r.getId(), r.getStatus(), r.getFailureReason());
    }
}