package com.example.demo.dto;

import org.springframework.core.io.Resource;

public class MaterialBillDownloadResponse {

    private final Resource resource;
    private final String originalFileName;
    private final String contentType;

    public MaterialBillDownloadResponse(
            Resource resource,
            String originalFileName,
            String contentType) {

        this.resource = resource;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
    }

    public Resource getResource() {
        return resource;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }
}
