package com.example.fileuploadservice.controller;

import com.example.fileuploadservice.dto.UploadResponse;
import com.example.fileuploadservice.entity.FileRecord;
import com.example.fileuploadservice.service.FileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService service;

    public FileController(FileService service) {
        this.service = service;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<UploadResponse> upload(
            @RequestPart("file") MultipartFile file,
            @RequestHeader(value = "Idempotency-Key", required = false) String idemKey
    ) {
        // service возвращает ТОЛЬКО uploadId
        String uploadId = service.startUpload(file, idemKey);

        UploadResponse response = new UploadResponse(
                uploadId,
                "PROCESSING"
        );

        return ResponseEntity.accepted().body(response);
    }

    @GetMapping("/{uploadId}")
    public ResponseEntity<FileRecord> status(@PathVariable String uploadId) {
        FileRecord rec = service.getStatus(uploadId);
        if (rec == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rec);
    }
}