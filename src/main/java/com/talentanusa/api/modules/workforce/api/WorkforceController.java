package com.talentanusa.api.modules.workforce.api;

import com.talentanusa.api.modules.workforce.api.WorkforceDtos.CreateEmployeeRequest;
import com.talentanusa.api.modules.workforce.api.WorkforceDtos.EmployeeResponse;
import com.talentanusa.api.modules.workforce.api.WorkforceDtos.MutateEmployeeRequest;
import com.talentanusa.api.modules.workforce.api.WorkforceDtos.MutationResponse;
import com.talentanusa.api.modules.workforce.domain.EmploymentStatus;
import com.talentanusa.api.modules.workforce.service.WorkforceService;
import com.talentanusa.api.shared.api.ApiResponse;
import com.talentanusa.api.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workforce/employees")
@RequiredArgsConstructor
@Tag(name = "Workforce", description = "Employee directory, onboarding, and transfer/promotion mutations")
public class WorkforceController {

    private final WorkforceService workforceService;

    @GetMapping
    @Operation(summary = "Search and filter employees")
    public ApiResponse<PageResponse<EmployeeResponse>> listEmployees(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(required = false) EmploymentStatus status,
            @ParameterObject @PageableDefault(size = 20, sort = "fullName") Pageable pageable
    ) {
        return ApiResponse.ok(workforceService.listEmployees(keyword, departmentId, branchId, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee details by ID")
    public ApiResponse<EmployeeResponse> getEmployee(@PathVariable UUID id) {
        return ApiResponse.ok(workforceService.getEmployee(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Onboard a new employee")
    public ApiResponse<EmployeeResponse> createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        return ApiResponse.ok("Employee created", workforceService.createEmployee(request));
    }

    @PostMapping("/{id}/mutations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Record employee promotion or branch/department transfer")
    public ApiResponse<MutationResponse> mutateEmployee(
            @PathVariable UUID id,
            @Valid @RequestBody MutateEmployeeRequest request
    ) {
        return ApiResponse.ok("Employee mutation recorded", workforceService.mutateEmployee(id, request));
    }

    @GetMapping("/{id}/mutations")
    @Operation(summary = "List employee mutation history")
    public ApiResponse<List<MutationResponse>> listMutations(@PathVariable UUID id) {
        return ApiResponse.ok(workforceService.listMutations(id));
    }
}

