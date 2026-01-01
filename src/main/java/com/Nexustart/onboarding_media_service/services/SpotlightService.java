package com.Nexustart.onboarding_media_service.services;

import com.Nexustart.onboarding_media_service.entities.Spotlight;
import com.Nexustart.onboarding_media_service.enums.VisibilityScope;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SpotlightService {
    List<Spotlight> getFeedForProject(String userProjectId);

    Spotlight createSpotlight(MultipartFile videoFile, String displayName, VisibilityScope scope, String projectId, String userId);

    @Transactional
    void approve(String id);
}
