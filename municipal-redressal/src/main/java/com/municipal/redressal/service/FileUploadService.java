package com.municipal.redressal.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png");

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty.");
        }
        if (file.getContentType() == null || !ALLOWED.contains(file.getContentType())) {
            throw new IllegalArgumentException("Only JPG and PNG images are allowed.");
        }
        try {
            Path dirPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dirPath);
            String ext = "image/png".equals(file.getContentType()) ? ".png" : ".jpg";
            String filename = UUID.randomUUID() + ext;
            Files.copy(file.getInputStream(), dirPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store uploaded image", e);
        }
    }
}