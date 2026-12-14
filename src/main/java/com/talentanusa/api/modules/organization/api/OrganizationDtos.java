package com.talentanusa.api.modules.organization.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class OrganizationDtos {

    private OrganizationDtos() {
    }

    public record CompanyProfileResponse(
            UUID id,
            String legalName,
            String shortCode,
            String taxIdNumber,
            String industry,
            String email,
            String phone,
            String headquartersAddress
    ) {
    }

    public record CreateBranchRequest(
            @NotBlank @Size(max = 20) String code,
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 80) String city,
            @Size(max = 255) String address,
            @Size(max = 50) String timezone
    ) {
    }

    public record BranchResponse(
            UUID id,
            String code,
            String name,
            String city,
            String address,
            String timezone,
            boolean active
    ) {
    }

    public record CreateDepartmentRequest(
            @NotBlank @Size(max = 20) String code,
            @NotBlank @Size(max = 120) String name,
            UUID parentDepartmentId
    ) {
    }

    public record DepartmentResponse(
            UUID id,
            String code,
            String name,
            UUID parentDepartmentId,
            String parentDepartmentName,
            boolean active
    ) {
    }

    public record CreateJobPositionRequest(
            @NotBlank @Size(max = 20) String code,
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 50) String levelName,
            @Size(max = 20) String gradeBand
    ) {
    }

    public record JobPositionResponse(
            UUID id,
            String code,
            String title,
            String levelName,
            String gradeBand,
            boolean active
    ) {
    }
}

