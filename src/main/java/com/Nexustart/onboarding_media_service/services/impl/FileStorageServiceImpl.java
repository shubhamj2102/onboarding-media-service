package com.Nexustart.onboarding_media_service.services.impl;

import com.Nexustart.onboarding_media_service.services.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {


    private final Path fileStorageLocation;

    @Autowired
    public FileStorageServiceImpl(@Value("${file.upload-dir}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Override
    public String storeFile(MultipartFile file) {
        // 1. Clean the file name (e.g., replace spaces with underscores)
        String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));

        // 2. Generate a unique name: e.g., "550e8400-e29b-intro.mp4"
        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName;

        try {
            // Check if the filename contains invalid characters
            if (uniqueFileName.contains("..")) {
                throw new RuntimeException("Filename contains invalid path sequence " + uniqueFileName);
            }

            // 3. Copy file to the target location (Replacing existing file with same name)
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // 4. Return the unique filename (you'll store this in the DB)
            return uniqueFileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + uniqueFileName + ". Please try again!", ex);
        }
    }

}
