package com.talentanusa.api.modules.organization.api;

import com.talentanusa.api.modules.organization.api.OrganizationDtos.BranchResponse;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CompanyProfileResponse;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CreateBranchRequest;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CreateDepartmentRequest;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CreateJobPositionRequest;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.DepartmentResponse;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.JobPositionResponse;
import com.talentanusa.api.modules.organization.service.OrganizationService;
import com.talentanusa.api.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/org")
@RequiredArgsConstructor
@Tag(name = "Organization", description = "Company profile, branch offices, departments, and job positions")
public class OrganizationController {

    private final OrganizationService organizationService;

    @GetMapping("/company")
    @Operation(summary = "Get active company profile")
    public ApiResponse<CompanyProfileResponse> getCompanyProfile() {
        return ApiResponse.ok(organizationService.getCompanyProfile());
    }

    @GetMapping("/branches")
    @Operation(summary = "List active branch offices")
    public ApiResponse<List<BranchResponse>> listBranches() {
        return ApiResponse.ok(organizationService.listBranches());
    }

    @PostMapping("/branches")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Create a new branch office")
    public ApiResponse<BranchResponse> createBranch(@Valid @RequestBody CreateBranchRequest request) {
        return ApiResponse.ok("Branch created", organizationService.createBranch(request));
    }

    @GetMapping("/departments")
    @Operation(summary = "List active departments")
    public ApiResponse<List<DepartmentResponse>> listDepartments() {
        return ApiResponse.ok(organizationService.listDepartments());
    }

    @PostMapping("/departments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Create a new department")
    public ApiResponse<DepartmentResponse> createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
        return ApiResponse.ok("Department created", organizationService.createDepartment(request));
    }

    @GetMapping("/positions")
    @Operation(summary = "List active job positions")
    public ApiResponse<List<JobPositionResponse>> listPositions() {
        return ApiResponse.ok(organizationService.listPositions());
    }

    @PostMapping("/positions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Create a new job position")
    public ApiResponse<JobPositionResponse> createPosition(@Valid @RequestBody CreateJobPositionRequest request) {
        return ApiResponse.ok("Job position created", organizationService.createPosition(request));
    }
}

