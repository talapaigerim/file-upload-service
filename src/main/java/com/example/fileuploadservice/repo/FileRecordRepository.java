package com.example.fileuploadservice.repo;

import com.example.fileuploadservice.entity.FileRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FileRecordRepository extends JpaRepository<FileRecord, String> {

    Optional<FileRecord> findByIdempotencyKey(String idempotencyKey);
}