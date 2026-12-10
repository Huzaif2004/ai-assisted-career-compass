package com.careercompass.service.implementation;


import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.careercompass.event.ResumeUploadEvent;
import com.careercompass.model.Resume;
import com.careercompass.model.User;
import com.careercompass.repository.ResumeRepository;
import com.careercompass.repository.UserRepository;
import com.careercompass.service.ResumeRegistrationService;

import jakarta.transaction.Transactional;
@Service 
public class ResumeRegistrationServiceImpl implements ResumeRegistrationService {

    public record NewResume(String originalFilename, String storageKey, String fileHash, long fileSize) {
    }

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher publisher;

    public ResumeRegistrationServiceImpl(ResumeRepository resumeRepository,
            UserRepository userRepository,
            ApplicationEventPublisher publisher) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.publisher = publisher;
    }

    @Override
    @Transactional 
    public Resume registerOrReuse(Long userId, NewResume info) {
        Optional<Resume> found = resumeRepository.findByUserIdAndFileHash(userId, info.fileHash());
        return found.isPresent() ? reuse(userId, found.get()) : create(userId, info);
    }

    private Resume create(Long userId, NewResume info) {
        User user = userRepository.getReferenceById(userId);
        Resume resume = resumeRepository.saveAndFlush(new Resume(
                user, info.originalFilename(), info.storageKey(), info.fileHash(), info.fileSize()));
        requestProcessing(resume); //resume is immediately persisted, so only one request wins the race condition and publishes an event
        return resume;
    }

    private Resume reuse(Long userId, Resume existing) {
        switch (existing.getStatus()) {
            case READY -> {
                // Already processed: just make it the active one.
                resumeRepository.findByUserIdAndActiveTrue(userId).stream().filter(
                    r -> !r.getId().equals(existing.getId())
                ).forEach(Resume::deactivate);
                existing.activate();
            }
            case FAILED -> {
                existing.resetForRetry();
                resumeRepository.saveAndFlush(existing);
                requestProcessing(existing);
            }
            case UPLOADED, PROCESSING -> {
            } // already waiting or running: leave it alone
        }
        return existing;
    }

    private void requestProcessing(Resume resume) {
        publisher.publishEvent(new ResumeUploadEvent(resume.getId()));
    }

}
