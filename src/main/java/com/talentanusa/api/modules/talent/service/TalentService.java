package com.talentanusa.api.modules.talent.service;

import com.talentanusa.api.modules.organization.domain.BranchOffice;
import com.talentanusa.api.modules.organization.domain.Department;
import com.talentanusa.api.modules.organization.repository.BranchOfficeRepository;
import com.talentanusa.api.modules.organization.repository.DepartmentRepository;
import com.talentanusa.api.modules.talent.api.TalentDtos.AdvanceStageRequest;
import com.talentanusa.api.modules.talent.api.TalentDtos.ApplicantResponse;
import com.talentanusa.api.modules.talent.api.TalentDtos.CreateApplicantRequest;
import com.talentanusa.api.modules.talent.api.TalentDtos.CreateOpeningRequest;
import com.talentanusa.api.modules.talent.api.TalentDtos.JobOpeningResponse;
import com.talentanusa.api.modules.talent.domain.Applicant;
import com.talentanusa.api.modules.talent.domain.JobOpening;
import com.talentanusa.api.modules.talent.domain.OpeningStatus;
import com.talentanusa.api.modules.talent.domain.PipelineStage;
import com.talentanusa.api.modules.talent.repository.ApplicantRepository;
import com.talentanusa.api.modules.talent.repository.JobOpeningRepository;
import com.talentanusa.api.shared.api.PageResponse;
import com.talentanusa.api.shared.exception.BusinessRuleException;
import com.talentanusa.api.shared.exception.ConflictException;
import com.talentanusa.api.shared.exception.ResourceNotFoundException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TalentService {

    private final JobOpeningRepository openingRepository;
    private final ApplicantRepository applicantRepository;
    private final DepartmentRepository departmentRepository;
    private final BranchOfficeRepository branchRepository;

    @Transactional(readOnly = true)
    public PageResponse<JobOpeningResponse> listOpenings(OpeningStatus status, Pageable pageable) {
        Page<JobOpening> page = (status != null)
                ? openingRepository.findAllByStatus(status, pageable)
                : openingRepository.findAll(pageable);
        return PageResponse.from(page.map(TalentService::toOpeningResponse));
    }

    @Transactional
    public JobOpeningResponse createOpening(CreateOpeningRequest request) {
        if (openingRepository.existsByRequisitionCodeIgnoreCase(request.requisitionCode())) {
            throw new ConflictException("Requisition code already exists: " + request.requisitionCode());
        }
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.departmentId()));
        BranchOffice branch = branchRepository.findById(request.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("BranchOffice", request.branchId()));

        JobOpening opening = new JobOpening();
        opening.setRequisitionCode(request.requisitionCode().toUpperCase());
        opening.setTitle(request.title());
        opening.setDepartment(department);
        opening.setBranch(branch);
        opening.setEmploymentType(request.employmentType());
        opening.setHeadcount(request.headcount());
        opening.setClosingDate(request.closingDate());
        opening.setDescription(request.description());

        return toOpeningResponse(openingRepository.save(opening));
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicantResponse> listApplicants(UUID openingId, PipelineStage stage, Pageable pageable) {
        Page<Applicant> page = (stage != null)
                ? applicantRepository.findAllByOpeningIdAndStage(openingId, stage, pageable)
                : applicantRepository.findAllByOpeningId(openingId, pageable);
        return PageResponse.from(page.map(TalentService::toApplicantResponse));
    }

    @Transactional
    public ApplicantResponse submitApplicant(CreateApplicantRequest request) {
        JobOpening opening = openingRepository.findById(request.openingId())
                .orElseThrow(() -> new ResourceNotFoundException("JobOpening", request.openingId()));
        if (opening.getStatus() != OpeningStatus.OPEN) {
            throw new BusinessRuleException("Cannot submit applicant to non-open requisition: " + opening.getStatus());
        }

        Applicant applicant = new Applicant();
        applicant.setOpening(opening);
        applicant.setFullName(request.fullName());
        applicant.setEmail(request.email().toLowerCase());
        applicant.setPhone(request.phone());
        if (request.source() != null && !request.source().isBlank()) {
            applicant.setSource(request.source().toUpperCase());
        }

        return toApplicantResponse(applicantRepository.save(applicant));
    }

    @Transactional
    public ApplicantResponse advanceStage(UUID applicantId, AdvanceStageRequest request) {
        Applicant applicant = applicantRepository.findById(applicantId)
                .orElseThrow(() -> new ResourceNotFoundException("Applicant", applicantId));

        if (applicant.getStage() == PipelineStage.HIRED || applicant.getStage() == PipelineStage.REJECTED) {
            throw new BusinessRuleException("Applicant is already in terminal stage: " + applicant.getStage());
        }

        applicant.setStage(request.nextStage());
        if (request.assessmentScore() != null) {
            applicant.setAssessmentScore(request.assessmentScore());
        }
        if (request.reviewerNotes() != null) {
            applicant.setReviewerNotes(request.reviewerNotes());
        }

        return toApplicantResponse(applicantRepository.save(applicant));
    }

    private static JobOpeningResponse toOpeningResponse(JobOpening opening) {
        return new JobOpeningResponse(
                opening.getId(),
                opening.getRequisitionCode(),
                opening.getTitle(),
                opening.getDepartment().getName(),
                opening.getBranch().getName(),
                opening.getEmploymentType(),
                opening.getHeadcount(),
                opening.getStatus(),
                opening.getClosingDate(),
                opening.getDescription()
        );
    }

    private static ApplicantResponse toApplicantResponse(Applicant applicant) {
        return new ApplicantResponse(
                applicant.getId(),
                applicant.getOpening().getId(),
                applicant.getOpening().getTitle(),
                applicant.getFullName(),
                applicant.getEmail(),
                applicant.getPhone(),
                applicant.getSource(),
                applicant.getStage(),
                applicant.getAssessmentScore(),
                applicant.getReviewerNotes(),
                applicant.getAppliedAt()
        );
    }
}

