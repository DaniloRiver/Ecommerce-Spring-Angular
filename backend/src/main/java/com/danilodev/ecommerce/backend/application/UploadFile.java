package com.danilodev.ecommerce.backend.application;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

public class UploadFile {
    private static final String IMG_DEFAULT = "default.jpg";
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp");

    private final Path folder;
    private final String baseUrl;

    public UploadFile(String uploadDir, String backendUrl) {
        this.folder = Path.of(uploadDir).toAbsolutePath().normalize();
        this.baseUrl = backendUrl + "/image/";
    }

    public String upload(MultipartFile multipartFile) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            return baseUrl + IMG_DEFAULT;
        }
        String extension = multipartFile.getContentType() == null
                ? null : EXTENSIONS.get(multipartFile.getContentType());
        if (extension == null) {
            throw new IllegalArgumentException("La imagen debe ser JPG, PNG, GIF o WEBP");
        }
        String name = UUID.randomUUID() + extension;
        Files.createDirectories(folder);
        try (InputStream input = multipartFile.getInputStream()) {
            Files.copy(input, folder.resolve(name));
        }
        return baseUrl + name;
    }

    /** Borra el archivo al que apunta la URL; la imagen por defecto se conserva. */
    public void delete(String url) throws IOException {
        if (url == null) {
            return;
        }
        String name = url.substring(url.lastIndexOf('/') + 1);
        if (name.isBlank() || name.equals(IMG_DEFAULT)) {
            return;
        }
        Path file = folder.resolve(name).normalize();
        if (folder.equals(file.getParent())) {
            Files.deleteIfExists(file);
        }
    }
}
