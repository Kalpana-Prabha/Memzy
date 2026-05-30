package com.memeverse.util;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

public final class FileUploadUtil {
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/png", "image/jpeg", "image/jpg", "image/gif", "image/webp"
    );
    private static final long MAX_BYTES = 5 * 1024 * 1024;

    private FileUploadUtil() {}

    /** Single upload root used for both saving and serving files. */
    public static Path uploadRoot(String servletContextRealPath) {
        Path devWebapp = Paths.get(System.getProperty("user.dir"), "src", "main", "webapp",
                DatabaseConfig.uploadBasePath());
        if (Files.isDirectory(devWebapp)) {
            return devWebapp;
        }
        if (servletContextRealPath != null && !servletContextRealPath.isBlank()) {
            return Paths.get(servletContextRealPath, DatabaseConfig.uploadBasePath());
        }
        return devWebapp;
    }

    public static Path webappUploadPath(String servletContextRealPath, String subfolder) {
        return uploadRoot(servletContextRealPath).resolve(subfolder);
    }

    public static String saveImage(Part part, Path targetDir, String prefix) throws IOException {
        validateImagePart(part);
        Files.createDirectories(targetDir);
        String ext = extensionFromFilename(part.getSubmittedFileName());
        String filename = prefix + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
        part.write(targetDir.resolve(filename).toString());
        return filename;
    }

    private static void validateImagePart(Part part) throws IOException {
        if (part == null || part.getSize() == 0) {
            throw new IOException("No file uploaded");
        }
        if (part.getSize() > MAX_BYTES) {
            throw new IOException("File exceeds 5MB limit");
        }
        String contentType = part.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new IOException("Only PNG, JPEG, GIF, or WebP images allowed");
        }
    }

    private static String extensionFromFilename(String filename) {
        if (filename == null || !filename.contains(".")) {
            return ".png";
        }
        return filename.substring(filename.lastIndexOf('.')).toLowerCase();
    }
}
