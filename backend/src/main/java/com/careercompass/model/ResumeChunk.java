package com.careercompass.model;

import com.careercompass.enums.SectionType;
import com.careercompass.util.VectorCodec;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "resume_chunks", uniqueConstraints = {
        @UniqueConstraint(name = "uk_resume_chunk_resume_index", columnNames = { "resume_id", "chunk_index" })
})
public class ResumeChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(name = "chunk_index", nullable = false)
    private int chunkIndex;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "embedding", nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] embedding;

    @Column(name = "embedding_model", nullable = false, length = 50)
    private String embeddingModel;

    @Enumerated(EnumType.STRING)
    @Column(name = "section_type", length = 20)
    private SectionType sectionType;
    /*
     * Extra info about each chunk(tells the chunk type (experience/skills))
     * for better retrieval during matching
     */

    @Column(name = "token_count")
    private int tokenCount;
    // tells how many tokens are in the chunk, useful for cost estimation and token
    // limit checks

    protected ResumeChunk() {

    }

    public ResumeChunk(int chunkIndex, String content, float[] vector, String embeddingModel, SectionType sectionType,
            int tokenCount) {
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("content required");
        if (vector == null || vector.length == 0)
            throw new IllegalArgumentException("vector required");
        this.chunkIndex = chunkIndex;
        this.content = content;
        this.embedding = VectorCodec.toBytes(vector);
        this.embeddingModel = embeddingModel;
        this.sectionType = sectionType;
        this.tokenCount = tokenCount;
    }

    public Long getId() {
        return id;
    }

    public Resume getResume() {
        return resume;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public String getContent() {
        return content;
    }

    public float[] getVector() {
        return VectorCodec.toFloats(embedding);
    }

    public String getEmbeddingModel() {
        return embeddingModel;
    }

    public SectionType getSectionType() {
        return sectionType;
    }

    public int getTokenCount() {
        return tokenCount;
    }

    // package-default setter for resume to avoid accidental changes from outside
    // the package
    void setResume(Resume resume) {
        this.resume = resume;
    }

}
