package com.careercompass.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careercompass.model.Resume;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findByUserIdAndFileHash(Long userId, String fileHash);

    List<Resume> findByUserIdAndActiveTrue(Long userId);

}
