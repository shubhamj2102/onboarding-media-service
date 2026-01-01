package com.Nexustart.onboarding_media_service.repositories;

import com.Nexustart.onboarding_media_service.entities.Spotlight;
import com.Nexustart.onboarding_media_service.enums.VisibilityScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpotlightRepository extends JpaRepository<Spotlight, String> {

    /**
     * This query retrieves:
     * 1. All GLOBAL spotlights (CEO/CHRO reels)
     * 2. PROJECT spotlights matching the specific Project ID
     * 3. Only items that are APPROVED
     */
    @Query("SELECT s FROM Spotlight s WHERE s.isApproved = true AND " +
            "(s.scope = :global OR s.projectId = :projectId)")
    List<Spotlight> findFeed(@Param("global") VisibilityScope global, @Param("projectId") String projectId);

    // Useful for Tech Leads to see pending videos for their project
    List<Spotlight> findByProjectIdAndIsApprovedFalse(String projectId);
}
