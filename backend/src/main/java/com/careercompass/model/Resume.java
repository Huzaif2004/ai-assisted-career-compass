package com.careercompass.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.hibernate.annotations.UpdateTimestamp;

import com.careercompass.enums.ResumeStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "resumes", indexes = {
        @Index(name = "idx_resume_user_active", columnList = "user_id,active"),

}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_resume_user_hash", columnNames = { "user_id", "file_hash" })
})
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Original filename is required")
    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    @Column(name = "file_hash", nullable = false, length = 64)
    private String fileHash;

    @Positive
    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ResumeStatus status = ResumeStatus.UPLOADED;

    @OneToMany(mappedBy = "resume", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeChunk> chunks = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    /*
     * The recovery job needs it to decide what counts as stuck:
     * 
     * status = PROCESSING, updatedAt = 40 minutes ago → probably crashed → recover
     * it
     * status = PROCESSING, updatedAt = 10 seconds ago → worker is still busy →
     * leave
     * it alone
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    /*
     * Without it, a resume that always fails (say a weird PDF that crashes your
     * parser) would be retried by the recovery job forever, wasting CPU and OpenAI
     * money every few minutes.
     */
    @Column(name = "attempts", nullable = false)
    private int attempts = 0;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(nullable = false)
    private boolean active = false;

    @Version
    private Long version;

    @Column(name = "storage_key", nullable = false)
    private String storageKey;

    protected Resume() {

    }

    public Resume(User user, String originalFilename, String storageKey, String fileHash, long fileSize) {
        this.user = user;
        this.originalFilename = originalFilename;
        this.storageKey = storageKey;
        this.fileHash = fileHash;
        this.fileSize = fileSize;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getFileHash() {
        return fileHash;
    }

    public long getFileSize() {
        return fileSize;
    }

    public ResumeStatus getStatus() {
        return status;
    }

    public List<ResumeChunk> getChunks() {
        return Collections.unmodifiableList(chunks);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Long getVersion() {
        return version;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public void markReady() {
        if (ResumeStatus.PROCESSING != this.status) {
            throw new IllegalStateException("Cannot mark resume as READY unless it is in PROCESSING state.");
        }
        this.status = ResumeStatus.READY;
        this.failureReason = null;
    }

    public void markFailed(String reason) {
        if (ResumeStatus.PROCESSING != this.status) {
            throw new IllegalStateException("Cannot mark resume as FAILED unless it is in PROCESSING state.");
        }
        this.status = ResumeStatus.FAILED;
        this.failureReason = (reason != null && reason.length() > 500) ? reason.substring(0, 500) : reason;
    }

    public void markProcessing() {
        if (ResumeStatus.UPLOADED != this.status) {
            throw new IllegalStateException("Cannot mark resume as PROCESSING unless it is in UPLOADED state.");
        }
        this.status = ResumeStatus.PROCESSING;
    }

    public void resetForRetry() {
        if (this.status != ResumeStatus.FAILED && this.status != ResumeStatus.PROCESSING) {
            throw new IllegalStateException("Only FAILED or PROCESSING resumes can be reset.");
        }
        this.status = ResumeStatus.UPLOADED;
        this.failureReason = null;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void addChunk(ResumeChunk chunk) {
        chunks.add(chunk);
        chunk.setResume(this);
    }

    /*
     * if the worker runs again (retry, crash recovery, user clicks Retry), the old
     * chunks from the previous attempt must be removed before new ones are saved.
     * Since your list is unmodifiable from outside, clearChunks() is how the
     * service does it. With orphanRemoval = true, removing a chunk from the list
     * deletes its row.
     */
    public void clearChunks() {
        chunks.clear();
    }

    public void incrementAttempts() {
        this.attempts++;
    }

    public int getAttempts() {
        return attempts;
    }

}
