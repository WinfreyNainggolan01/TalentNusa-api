package com.talentanusa.api.modules.workforce.api;

import com.talentanusa.api.modules.workforce.domain.EmploymentStatus;
import com.talentanusa.api.modules.workforce.domain.EmploymentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public final class WorkforceDtos {

    private WorkforceDtos() {
    }

    public record CreateEmployeeRequest(
            @NotBlank @Size(max = 30) String employeeCode,
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Email @Size(max = 150) String workEmail,
            @Size(max = 30) String phoneNumber,
            @NotNull UUID branchId,
            @NotNull UUID departmentId,
            @NotNull UUID positionId,
            UUID managerId,
            @NotNull EmploymentType employmentType,
            @NotNull LocalDate joinDate,
            boolean createLoginAccount,
            String initialPassword
    ) {
    }

    public record MutateEmployeeRequest(
            @NotBlank @Size(max = 40) String mutationType,
            @NotNull UUID toBranchId,
            @NotNull UUID toDepartmentId,
            @NotNull UUID toPositionId,
            @NotNull LocalDate effectiveDate,
            @Size(max = 255) String reason
    ) {
    }

    public record EmployeeResponse(
            UUID id,
            String employeeCode,
            String fullName,
            String workEmail,
            String phoneNumber,
            String branchName,
            String departmentName,
            String positionTitle,
            String managerName,
            EmploymentType employmentType,
            EmploymentStatus status,
            LocalDate joinDate
    ) {
    }

    public record MutationResponse(
            UUID id,
            String mutationType,
            String fromBranch,
            String toBranch,
            String fromDepartment,
            String toDepartment,
            String fromPosition,
            String toPosition,
            LocalDate effectiveDate,
            String reason
    ) {
    }
}

