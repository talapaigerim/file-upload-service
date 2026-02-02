package com.example.fileuploadservice.service;

import com.example.fileuploadservice.entity.FileRecord;
import com.example.fileuploadservice.repo.FileRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class FileService {

    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    private final FileRecordRepository repo;

    public FileService(FileRecordRepository repo) {
        this.repo = repo;
    }

    public String startUpload(MultipartFile file, String idemKey) {

        // 1️⃣ Идемпотентность
        if (idemKey != null && !idemKey.isBlank()) {
            var existing = repo.findByIdempotencyKey(idemKey);
            if (existing.isPresent()) {
                log.warn("Idempotent retry detected, returning existing uploadId={}",
                        existing.get().getUploadId());
                return existing.get().getUploadId();
            }
        } else {
            log.warn("Idempotency-Key is blank, proceeding without idempotency");
        }

        // 2️⃣ uploadId вручную
        String uploadId = UUID.randomUUID().toString();
        long now = System.currentTimeMillis();

        FileRecord rec = new FileRecord(
                uploadId,
                idemKey,
                file.getOriginalFilename(),
                null,
                "PROCESSING",
                now
        );
        repo.save(rec);

        try {
            // ✅ 3️⃣ Сохраняем файл СРАЗУ в storage (НЕ temp)
            Path storageDir = Path.of("storage");
            Files.createDirectories(storageDir);

            Path savedFile = storageDir.resolve(uploadId + "_" + file.getOriginalFilename());

            // важно: лучше копировать поток, чем transferTo во временные папки
            try (var in = file.getInputStream()) {
                Files.copy(in, savedFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // ✅ 4️⃣ async: теперь просто обновляем статус (файл уже на месте)
            CompletableFuture.runAsync(() -> processUpload(uploadId, savedFile));

        } catch (Exception e) {
            log.error("Failed to prepare upload {}", uploadId, e);
            rec.setStatus("FAILED");
            repo.save(rec);
        }

        return uploadId;
    }

    private void processUpload(String uploadId, Path savedFile) {
        try {
            FileRecord rec = repo.findById(uploadId).orElseThrow();

            rec.setStoragePath(savedFile.toString());
            rec.setStatus("UPLOADED");
            repo.save(rec);

            log.info("Upload completed: {}", uploadId);

        } catch (Exception e) {
            log.error("Upload failed: {}", uploadId, e);

            repo.findById(uploadId).ifPresent(r -> {
                r.setStatus("FAILED");
                repo.save(r);
            });
        }
    }

    public FileRecord getStatus(String uploadId) {
        return repo.findById(uploadId).orElse(null);
    }
}