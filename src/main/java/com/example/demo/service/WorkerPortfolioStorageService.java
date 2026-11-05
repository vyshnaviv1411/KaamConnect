package com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WorkerPortfolioStorageService {

    private final WorkerProfilePhotoStorageService photoStorageService;

    public WorkerPortfolioStorageService(
            WorkerProfilePhotoStorageService photoStorageService) {

        this.photoStorageService = photoStorageService;
    }

    public String store(org.springframework.web.multipart.MultipartFile file) {
        return photoStorageService.store(file);
    }

    public java.nio.file.Path load(String fileName) {
        return photoStorageService.load(fileName);
    }

    public void delete(String fileName) {
        photoStorageService.delete(fileName);
    }
}
