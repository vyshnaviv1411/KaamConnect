package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

class AdminProfilePhotoStorageServiceTest {

    @TempDir
    Path tempDirectory;

    @Test
    void storesLoadsAndDeletesValidatedPhoto() throws Exception {
        AdminProfilePhotoStorageService storage =
                new AdminProfilePhotoStorageService(
                        tempDirectory.toString());
        byte[] image = pngImage();

        String fileName = storage.store(new MockMultipartFile(
                "file", "admin.png", "image/png", image));

        Path stored = storage.load(fileName);
        assertTrue(Files.isRegularFile(stored));
        assertTrue(fileName.matches("^[a-f0-9-]{36}\\.png$"));

        storage.delete(fileName);

        assertFalse(Files.exists(stored));
    }

    @Test
    void rejectsContentThatIsNotAnImage() {
        AdminProfilePhotoStorageService storage =
                new AdminProfilePhotoStorageService(
                        tempDirectory.toString());
        MockMultipartFile invalidImage = new MockMultipartFile(
                "file", "admin.png", "image/png",
                "not an image".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> storage.store(invalidImage));

        assertEquals(400, exception.getStatusCode().value());
    }

    private byte[] pngImage() throws Exception {
        BufferedImage image = new BufferedImage(
                2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        return bytes.toByteArray();
    }
}
