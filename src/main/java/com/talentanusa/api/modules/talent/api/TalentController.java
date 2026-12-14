package com.talentanusa.api.modules.talent.api;

import com.talentanusa.api.modules.talent.api.TalentDtos.AdvanceStageRequest;
import com.talentanusa.api.modules.talent.api.TalentDtos.ApplicantResponse;
import com.talentanusa.api.modules.talent.api.TalentDtos.CreateApplicantRequest;
import com.talentanusa.api.modules.talent.api.TalentDtos.CreateOpeningRequest;
import com.talentanusa.api.modules.talent.api.TalentDtos.JobOpeningResponse;
import com.talentanusa.api.modules.talent.domain.OpeningStatus;
import com.talentanusa.api.modules.talent.domain.PipelineStage;
import com.talentanusa.api.modules.talent.service.TalentService;
import com.talentanusa.api.shared.api.ApiResponse;
import com.talentanusa.api.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/talent")
@RequiredArgsConstructor
@Tag(name = "Talent Acquisition", description = "Job requisitions and candidate hiring pipeline")
public class TalentController {

    private final TalentService talentService;

    @GetMapping("/openings")
    @Operation(summary = "List job openings")
    public ApiResponse<PageResponse<JobOpeningResponse>> listOpenings(
            @RequestParam(required = false) OpeningStatus status,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(talentService.listOpenings(status, pageable));
    }

    @PostMapping("/openings")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'RECRUITER')")
    @Operation(summary = "Publish a new job opening")
    public ApiResponse<JobOpeningResponse> createOpening(@Valid @RequestBody CreateOpeningRequest request) {
        return ApiResponse.ok("Job opening created", talentService.createOpening(request));
    }

    @GetMapping("/openings/{openingId}/applicants")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'RECRUITER', 'MANAGER')")
    @Operation(summary = "List applicants for a job opening")
    public ApiResponse<PageResponse<ApplicantResponse>> listApplicants(
            @PathVariable UUID openingId,
            @RequestParam(required = false) PipelineStage stage,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(talentService.listApplicants(openingId, stage, pageable));
    }

    @PostMapping("/applicants")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'RECRUITER')")
    @Operation(summary = "Register a candidate application")
    public ApiResponse<ApplicantResponse> submitApplicant(@Valid @RequestBody CreateApplicantRequest request) {
        return ApiResponse.ok("Applicant submitted", talentService.submitApplicant(request));
    }

    @PatchMapping("/applicants/{applicantId}/stage")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'RECRUITER', 'MANAGER')")
    @Operation(summary = "Advance applicant hiring stage")
    public ApiResponse<ApplicantResponse> advanceStage(
            @PathVariable UUID applicantId,
            @Valid @RequestBody AdvanceStageRequest request
    ) {
        return ApiResponse.ok("Applicant stage updated", talentService.advanceStage(applicantId, request));
    }
}

