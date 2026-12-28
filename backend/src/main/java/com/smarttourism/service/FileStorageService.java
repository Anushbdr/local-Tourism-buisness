package com.smarttourism.service;

import com.smarttourism.config.AppProperties;
import com.smarttourism.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Modular local file storage service.
 * Designed so it can later be swapped with S3 / GCS / Azure Blob without changing controllers.
 */
@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp"
    );

    private final Path uploadRoot;
    private final long maxSizeBytes;

    public FileStorageService(AppProperties appProperties) {
        this.uploadRoot = Paths.get(appProperties.getUploadDir()).toAbsolutePath().normalize();
        this.maxSizeBytes = appProperties.getMaxImageSizeBytes();
    }

    public String storeImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select an image file to upload.");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BadRequestException("Image file size must not exceed 5 MB.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException("Only JPG, PNG, and WEBP image files are allowed.");
        }

        String originalName = file.getOriginalFilename();
        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Unsupported file extension. Allowed: .jpg, .jpeg, .png, .webp");
        }

        String safeFolder = folder.replaceAll("[^a-zA-Z0-9_-]", "");
        if (safeFolder.isBlank()) {
            safeFolder = "misc";
        }

        try {
            Path targetDir = uploadRoot.resolve(safeFolder).normalize();
            if (!targetDir.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid upload destination.");
            }
            Files.createDirectories(targetDir);

            String filename = UUID.randomUUID() + "." + extension;
            Path targetFile = targetDir.resolve(filename).normalize();
            if (!targetFile.startsWith(targetDir)) {
                throw new BadRequestException("Invalid target filename.");
            }

            try (InputStream in = file.getInputStream()) {
                Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return "/uploads/" + safeFolder + "/" + filename;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store uploaded image.", ex);
        }
    }

    public void deleteImageIfLocal(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("/uploads/")) {
            return;
        }
        try {
            String relative = imageUrl.substring("/uploads/".length());
            Path filePath = uploadRoot.resolve(relative).normalize();
            if (filePath.startsWith(uploadRoot)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
            // Keep database deletion resilient if the file is already missing
        }
    }

    private String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
