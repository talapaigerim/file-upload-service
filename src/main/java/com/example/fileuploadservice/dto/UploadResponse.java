package com.example.fileuploadservice.dto;

public class UploadResponse {

    private String uploadId;
    private String status;

    public UploadResponse(String uploadId, String status) {
        this.uploadId = uploadId;
        this.status = status;
    }

    public String getUploadId() {
        return uploadId;
    }

    public String getStatus() {
        return status;
    }
}