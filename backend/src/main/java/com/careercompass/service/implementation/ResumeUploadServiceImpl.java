package com.careercompass.service.implementation;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.careercompass.dto.response.ValidatedFileResponse;
import com.careercompass.model.Resume;
import com.careercompass.repository.UserRepository;
import com.careercompass.service.FileStorageService;
import com.careercompass.service.ResumeFileValidatorService;
import com.careercompass.service.ResumeRegistrationService;
import com.careercompass.service.ResumeUploadService;
import com.careercompass.service.implementation.ResumeRegistrationServiceImpl.NewResume;
import com.careercompass.util.HashUtil;

@Service
public class ResumeUploadServiceImpl implements ResumeUploadService {

    private final ResumeFileValidatorService validator;
    private final FileStorageService storage;
    private final ResumeRegistrationService registration;

    public ResumeUploadServiceImpl(ResumeFileValidatorService validator,
            FileStorageService storage,
            ResumeRegistrationService registration,
            UserRepository userRepository) {
        this.validator = validator;
        this.storage = storage;
        this.registration = registration;

    }

    @Override
    public Resume upload(Long userId, MultipartFile file) {
        ValidatedFileResponse validated = validator.validate(file);

        String hash = HashUtil.sha256Hex(validated.bytes());
        String storageKey = "resumes/%d/%s.%s".formatted(userId, hash, validated.extension());

        // Key contains the hash: same key = same bytes, so storing twice is harmless.
        storage.store(storageKey, validated.bytes());

        NewResume info = new NewResume(
                validated.originalFilename(), storageKey, hash, validated.bytes().length);

        try {
            return registration.registerOrReuse(userId, info);

        } catch (DataIntegrityViolationException  | ObjectOptimisticLockingFailureException e) {
            // Two identical uploads raced and the other one committed first.
            // Run it again: the lookup will now find that row.
            return registration.registerOrReuse(userId, info);

        }
    }

}
