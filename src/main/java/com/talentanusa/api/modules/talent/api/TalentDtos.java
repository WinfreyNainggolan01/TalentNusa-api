package com.talentanusa.api.modules.talent.api;

import com.talentanusa.api.modules.talent.domain.OpeningStatus;
import com.talentanusa.api.modules.talent.domain.PipelineStage;
import com.talentanusa.api.modules.workforce.domain.EmploymentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class TalentDtos {

    private TalentDtos() {
    }

    public record CreateOpeningRequest(
            @NotBlank @Size(max = 30) String requisitionCode,
            @NotBlank @Size(max = 150) String title,
            @NotNull UUID departmentId,
            @NotNull UUID branchId,
            @NotNull EmploymentType employmentType,
            @Min(1) int headcount,
            LocalDate closingDate,
            String description
    ) {
    }

    public record JobOpeningResponse(
            UUID id,
            String requisitionCode,
            String title,
            String departmentName,
            String branchName,
            EmploymentType employmentType,
            int headcount,
            OpeningStatus status,
            LocalDate closingDate,
            String description
    ) {
    }

    public record CreateApplicantRequest(
            @NotNull UUID openingId,
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @Size(max = 40) String phone,
            @Size(max = 60) String source
    ) {
    }

    public record AdvanceStageRequest(
            @NotNull PipelineStage nextStage,
            @Min(0) @Max(100) Integer assessmentScore,
            @Size(max = 500) String reviewerNotes
    ) {
    }

    public record ApplicantResponse(
            UUID id,
            UUID openingId,
            String openingTitle,
            String fullName,
            String email,
            String phone,
            String source,
            PipelineStage stage,
            Integer assessmentScore,
            String reviewerNotes,
            Instant appliedAt
    ) {
    }
}

