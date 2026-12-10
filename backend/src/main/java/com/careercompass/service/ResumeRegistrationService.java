package com.careercompass.service;

import com.careercompass.model.Resume;
import com.careercompass.service.implementation.ResumeRegistrationServiceImpl.NewResume;

public interface ResumeRegistrationService {
    public Resume registerOrReuse(Long userId, NewResume info);

}