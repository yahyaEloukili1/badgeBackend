package com.port.laayounebadge.service;

import com.port.laayounebadge.config.AppProperties;
import com.port.laayounebadge.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final AppProperties appProperties;

    public String storePhoto(MultipartFile file) {
        return storeFile(file, appProperties.getUpload().getPhotoDir());
    }

    public String storeQrCode(MultipartFile file) {
        return storeFile(file, appProperties.getUpload().getQrcodeDir());
    }

    public String storeBytes(byte[] data, String filename, String directory) {
        try {
            Path dir = Paths.get(directory);
            Files.createDirectories(dir);
            Path target = dir.resolve(filename);
            Files.write(target, data);
            return target.toString();
        } catch (IOException e) {
            throw new BadRequestException("Erreur lors du stockage du fichier: " + e.getMessage());
        }
    }

    private String storeFile(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide");
        }
        try {
            // Use absolute path based on working directory
            Path dir = Paths.get(System.getProperty("user.dir"), directory);
            Files.createDirectories(dir);
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID() + extension;
            Path target = dir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException e) {
            throw new BadRequestException("Erreur lors du stockage du fichier: " + e.getMessage());
        }
    }

    public byte[] readFile(String path) {
        try {
            return Files.readAllBytes(Paths.get(path));
        } catch (IOException e) {
            throw new BadRequestException("Fichier introuvable: " + path);
        }
    }
}