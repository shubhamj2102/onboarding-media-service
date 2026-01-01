package com.Nexustart.onboarding_media_service.controllers;

import com.Nexustart.onboarding_media_service.entities.Spotlight;
import com.Nexustart.onboarding_media_service.enums.VisibilityScope;
import com.Nexustart.onboarding_media_service.services.SpotlightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/spotlight")
public class SpotlightController {

    @Autowired
    private  SpotlightService spotlightService;

    /**
     * UPLOAD API
     * Logic:
     * - CEO/CHRO (ADMIN) can set scope to GLOBAL.
     * - Tech Lead/Candidate must set scope to PROJECT.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Spotlight> uploadReel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("displayName") String displayName,
            @RequestParam("scope") VisibilityScope scope,
            @RequestParam(value = "projectId", required = false) String projectId, @RequestHeader("x-user-id") String userId
    ) throws IOException {

//        // 1. Get User Info from the JWT Token (Role and UserID)
//        String userId = auth.getName();
//        boolean isAdmin = auth.getAuthorities().stream()
//                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
//
//        // 2. Validation Logic
//        if (scope == VisibilityScope.GLOBAL && !isAdmin) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Only Admin can upload GLOBAL reels
//        }

        Spotlight savedSpotlight = spotlightService.createSpotlight(file, displayName, scope, projectId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedSpotlight);
    }

    /**
     * THE FEED API (The most important one for the candidate)
     * Logic: Returns (Global Reels) + (Reels for the User's Project)
     */
    @GetMapping("/feed")
    public ResponseEntity<List<Spotlight>> getMyFeed(@RequestParam("projectId") String userProjectId) {
        // Query logic: SELECT * FROM reels WHERE scope='GLOBAL' OR (scope='PROJECT' AND projectId=?)
        List<Spotlight> feed = spotlightService.getFeedForProject(userProjectId);
        return ResponseEntity.ok(feed);
    }

    /**
     * APPROVAL API (For Tech Leads)
     */
    @PatchMapping("/{reelId}/approve")
//    @PreAuthorize("hasRole('TECH_LEAD') or hasRole('ADMIN')")
    public ResponseEntity<Void> approveReel(@PathVariable String reelId) {
        spotlightService.approve(reelId);
        return ResponseEntity.ok().build();
    }
}
