package com.example.fileuploadservice.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "files",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "idempotencyKey")
        }
)
public class FileRecord {

    @Id
    private String uploadId;

    private String idempotencyKey;

    private String originalName;
    private String storagePath;

    private String status; // PROCESSING / UPLOADED / FAILED
    private long createdAtMs;

    public FileRecord() {}

    public FileRecord(
            String uploadId,
            String idempotencyKey,
            String originalName,
            String storagePath,
            String status,
            long createdAtMs
    ) {
        this.uploadId = uploadId;
        this.idempotencyKey = idempotencyKey;
        this.originalName = originalName;
        this.storagePath = storagePath;
        this.status = status;
        this.createdAtMs = createdAtMs;
    }

    // getters / setters

    public String getUploadId() { return uploadId; }
    public void setUploadId(String uploadId) { this.uploadId = uploadId; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }

    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAtMs() { return createdAtMs; }
    public void setCreatedAtMs(long createdAtMs) { this.createdAtMs = createdAtMs; }
}