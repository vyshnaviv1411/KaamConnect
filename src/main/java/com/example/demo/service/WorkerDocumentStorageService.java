
package com.example.demo.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WorkerDocumentStorageService {

    private final Path uploadDirectory;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public WorkerDocumentStorageService(
            @Value("${app.upload.worker-documents-dir}")
            String directory) {

        this.uploadDirectory = Paths.get(directory)
                .toAbsolutePath()
                .normalize();
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a document");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Document must not exceed 5 MB");
        }

        try {
            byte[] bytes = file.getBytes();

            String extension = detectExtension(bytes);

            Files.createDirectories(uploadDirectory);

            Path realDirectory = uploadDirectory.toRealPath();

            String storedName = UUID.randomUUID() + extension;

            Path destination = realDirectory.resolve(storedName).normalize();

            if (!destination.getParent().equals(realDirectory)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid file path");
            }

            Files.write(
                    destination,
                    bytes,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE);

            return storedName;

        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to store document");
        }
    }

    private String detectExtension(byte[] bytes) {

        // PNG signature
        if (bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && (bytes[1] & 0xFF) == 0x50
                && (bytes[2] & 0xFF) == 0x4E
                && (bytes[3] & 0xFF) == 0x47
                && (bytes[4] & 0xFF) == 0x0D
                && (bytes[5] & 0xFF) == 0x0A
                && (bytes[6] & 0xFF) == 0x1A
                && (bytes[7] & 0xFF) == 0x0A) {
            return ".png";
        }

        // JPEG signature
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }

        // PDF signature
        if (bytes.length >= 5
                && bytes[0] == '%'
                && bytes[1] == 'P'
                && bytes[2] == 'D'
                && bytes[3] == 'F'
                && bytes[4] == '-') {
            return ".pdf";
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only valid JPEG, PNG and PDF documents are allowed");
    }

    public Path load(String fileName) {

        if (fileName == null
                || !fileName.matches(
                        "^[a-fA-F0-9-]{36}\\.(jpg|png|pdf)$")) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Document not found");
        }

        try {
            Path realDirectory = uploadDirectory.toRealPath();

            Path path = realDirectory.resolve(fileName).normalize();

            if (!path.getParent().equals(realDirectory)
                    || Files.isSymbolicLink(path)
                    || !Files.isRegularFile(
                            path, LinkOption.NOFOLLOW_LINKS)) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found");
            }

            return path;

        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Document not found");
        }
    }

    public void delete(String fileName) {

        try {
            Files.deleteIfExists(load(fileName));

        } catch (ResponseStatusException e) {
            // File is already missing or inaccessible.
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to delete document");
        }
    }
}
