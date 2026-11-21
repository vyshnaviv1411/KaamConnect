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
public class OpportunityPhotoStorageService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private final Path uploadDirectory;

    public OpportunityPhotoStorageService(
            @Value("${app.upload.opportunity-photos-dir}") String directory) {

        this.uploadDirectory = Paths.get(directory)
                .toAbsolutePath()
                .normalize();
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw badRequest("Please select a valid photo");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw badRequest("Each photo must be 5 MB or smaller");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/png"))) {
            throw badRequest("Only JPEG and PNG photos are allowed");
        }

        try {
            var image = ImageIO.read(file.getInputStream());

            if (image == null) {
                throw badRequest("The uploaded file is not a valid image");
            }

            if (image.getWidth() > 6000 || image.getHeight() > 6000) {
                throw badRequest("Image dimensions must not exceed 6000 x 6000");
            }

        } catch (IOException exception) {
            throw badRequest("Unable to read the uploaded photo");
        }

        String extension = contentType.equalsIgnoreCase("image/png")
                ? ".png" : ".jpg";

        String fileName = UUID.randomUUID() + extension;

        try {
            Files.createDirectories(uploadDirectory);

            Path destination = uploadDirectory
                    .resolve(fileName)
                    .normalize();

            if (!destination.getParent().equals(uploadDirectory)) {
                throw badRequest("Invalid file path");
            }

            Files.copy(file.getInputStream(), destination);

            return fileName;

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to save the uploaded photo"
            );
        }
    }

    public Path load(String fileName) {

        if (fileName == null ||
                !fileName.matches("^[a-fA-F0-9-]{36}\\.(jpg|png)$")) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Photo not found");
        }

        Path path = uploadDirectory.resolve(fileName).normalize();

        if (!path.getParent().equals(uploadDirectory)
                || !Files.isRegularFile(path)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Photo not found");
        }

        return path;
    }

    public void delete(String fileName) {

        try {
            Files.deleteIfExists(load(fileName));
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to delete photo"
            );
        } catch (ResponseStatusException ignored) {
            // Already absent.
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message);
    }
}