package com.example.demo.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerProfilePhotoStorageService {

    private final Path uploadDirectory;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public CustomerProfilePhotoStorageService(
            @Value("${app.upload.customer-profile-dir}") String directory) {

        this.uploadDirectory = Paths.get(directory)
                .toAbsolutePath()
                .normalize();
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a photo"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Photo size must not exceed 5 MB"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                (!contentType.equalsIgnoreCase("image/jpeg")
                && !contentType.equalsIgnoreCase("image/png"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPEG and PNG images are allowed"
            );
        }

        String extension = contentType.equalsIgnoreCase("image/png")
                ? ".png"
                : ".jpg";

        // Validate that the uploaded content is actually an image.
        try {
            var image = ImageIO.read(file.getInputStream());

            if (image == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid image file"
                );
            }

            if (image.getWidth() > 6000 || image.getHeight() > 6000) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Image dimensions must not exceed 6000 x 6000"
                );
            }

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read image file"
            );
        }

        String fileName = UUID.randomUUID().toString() + extension;

        try {
            Files.createDirectories(uploadDirectory);

            Path destination = uploadDirectory
                    .resolve(fileName)
                    .normalize();

            if (!destination.getParent().equals(uploadDirectory)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid file path"
                );
            }

            Files.copy(file.getInputStream(), destination);

            return fileName;

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to store profile photo"
            );
        }
    }

    public Path load(String fileName) {

        if (fileName == null || fileName.isBlank()
                || !fileName.matches(
                    "^[a-fA-F0-9-]{36}\\.(jpg|png)$")) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profile photo not found"
            );
        }

        Path filePath = uploadDirectory
                .resolve(fileName)
                .normalize();

        if (!filePath.getParent().equals(uploadDirectory)
                || !Files.isRegularFile(filePath)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profile photo not found"
            );
        }

        return filePath;
    }

    public void delete(String fileName) {

        if (fileName == null || fileName.isBlank()) {
            return;
        }

        try {
            Path filePath = load(fileName);
            Files.deleteIfExists(filePath);

        } catch (ResponseStatusException e) {
            // The file may already have been deleted.
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to delete profile photo"
            );
        }
    }
}