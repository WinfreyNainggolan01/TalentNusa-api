package com.talentanusa.api.modules.engagement.api;

import com.talentanusa.api.modules.engagement.domain.CoreValue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class EngagementDtos {

    private EngagementDtos() {
    }

    public record CreateAnnouncementRequest(
            @NotBlank @Size(max = 150) String title,
            @Size(max = 40) String category,
            @NotBlank String content,
            boolean pinned
    ) {
    }

    public record AnnouncementResponse(
            UUID id,
            String title,
            String category,
            String content,
            boolean pinned,
            Instant publishedAt
    ) {
    }

    public record CreateRecognitionRequest(
            @NotNull UUID recipientEmployeeId,
            @NotNull CoreValue coreValue,
            @Min(5) @Max(100) int points,
            @NotBlank @Size(max = 400) String message
    ) {
    }

    public record RecognitionResponse(
            UUID id,
            String senderName,
            String recipientName,
            CoreValue coreValue,
            int points,
            String message,
            Instant createdAt
    ) {
    }

    public record LeaderboardEntry(
            UUID employeeId,
            String employeeCode,
            String fullName,
            String departmentName,
            long totalPoints
    ) {
    }
}

