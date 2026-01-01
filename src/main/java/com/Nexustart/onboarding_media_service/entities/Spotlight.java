package com.Nexustart.onboarding_media_service.entities;

import com.Nexustart.onboarding_media_service.enums.VisibilityScope;
import jakarta.persistence.*;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Spotlight {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String videoUrl;
    private String displayName;

    @Enumerated(EnumType.STRING)
    private VisibilityScope scope; // GLOBAL or PROJECT

    private String projectId; // null if scope is GLOBAL
    private String uploadedByUserId;

    private boolean isApproved; // For Candidate uploads
}
