package com.Nexustart.onboarding_media_service.services.impl;

import com.Nexustart.onboarding_media_service.entities.Spotlight;
import com.Nexustart.onboarding_media_service.enums.VisibilityScope;
import com.Nexustart.onboarding_media_service.repositories.SpotlightRepository;
import com.Nexustart.onboarding_media_service.services.FileStorageService;
import com.Nexustart.onboarding_media_service.services.SpotlightService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class SpotlightServiceImpl implements SpotlightService {

    @Value("${app.video-base-url}")
    private String videoBaseUrl;

    @Autowired
    private SpotlightRepository spotlightRepository;
    @Autowired
    private FileStorageService storageService; // Your S3/Local storage logic

    @Override
    public List<Spotlight> getFeedForProject(String userProjectId) {
        // Fetch Global Management Reels + Project Specific Reels
        return spotlightRepository.findFeed(VisibilityScope.GLOBAL, userProjectId);
    }

    @Override
    public Spotlight createSpotlight(MultipartFile videoFile, String displayName, VisibilityScope scope, String projectId, String userId) {
        // Save the actual file to disk and get the unique name
        String fileName = storageService.storeFile(videoFile);

        // 2. Build the full URL using the injected property
        // This ensures the URL is fully qualified (e.g., http://localhost:8080/...)
        String videoUrl = videoBaseUrl + fileName;

        Spotlight spotlight = new Spotlight();
        spotlight.setVideoUrl(videoUrl);
        spotlight.setDisplayName(displayName);
        spotlight.setScope(scope);
        spotlight.setProjectId(projectId);
        spotlight.setUploadedByUserId(userId);

        // Auto-approve logic could go here if user is ADMIN
        spotlight.setApproved(true);
        return spotlightRepository.save(spotlight);
    }

    /**
     * Approves a spotlight video so it becomes visible in the feed.
     * @param id The unique ID of the spotlight to approve.
     */
    @Transactional
    @Override
    public void approve(String id) {
        // 1. Find the spotlight by ID
        Spotlight spotlight = spotlightRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Spotlight not found with id: " + id));

        // 2. Update the status
        spotlight.setApproved(true);

        // 3. Save the changes
        // Note: With @Transactional, explicit .save() isn't always needed,
        // but it's good practice for clarity.
        spotlightRepository.save(spotlight);

        System.out.println(">>> Spotlight " + id + " has been approved.");
    }
}
