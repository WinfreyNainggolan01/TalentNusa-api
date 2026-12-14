package com.talentanusa.api.modules.organization.service;

import com.talentanusa.api.modules.organization.api.OrganizationDtos.BranchResponse;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CompanyProfileResponse;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CreateBranchRequest;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CreateDepartmentRequest;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.CreateJobPositionRequest;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.DepartmentResponse;
import com.talentanusa.api.modules.organization.api.OrganizationDtos.JobPositionResponse;
import com.talentanusa.api.modules.organization.domain.BranchOffice;
import com.talentanusa.api.modules.organization.domain.CompanyProfile;
import com.talentanusa.api.modules.organization.domain.Department;
import com.talentanusa.api.modules.organization.domain.JobPosition;
import com.talentanusa.api.modules.organization.repository.BranchOfficeRepository;
import com.talentanusa.api.modules.organization.repository.CompanyProfileRepository;
import com.talentanusa.api.modules.organization.repository.DepartmentRepository;
import com.talentanusa.api.modules.organization.repository.JobPositionRepository;
import com.talentanusa.api.shared.exception.ConflictException;
import com.talentanusa.api.shared.exception.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final CompanyProfileRepository companyProfileRepository;
    private final BranchOfficeRepository branchOfficeRepository;
    private final DepartmentRepository departmentRepository;
    private final JobPositionRepository jobPositionRepository;

    @Transactional(readOnly = true)
    public CompanyProfileResponse getCompanyProfile() {
        CompanyProfile company = companyProfileRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CompanyProfile", "default"));
        return new CompanyProfileResponse(
                company.getId(),
                company.getLegalName(),
                company.getShortCode(),
                company.getTaxIdNumber(),
                company.getIndustry(),
                company.getEmail(),
                company.getPhone(),
                company.getHeadquartersAddress()
        );
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> listBranches() {
        return branchOfficeRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(OrganizationService::toBranchResponse)
                .toList();
    }

    @Transactional
    public BranchResponse createBranch(CreateBranchRequest request) {
        if (branchOfficeRepository.existsByCodeIgnoreCase(request.code())) {
            throw new ConflictException("Branch code already exists: " + request.code());
        }
        BranchOffice branch = new BranchOffice();
        branch.setCode(request.code().toUpperCase());
        branch.setName(request.name());
        branch.setCity(request.city());
        branch.setAddress(request.address());
        if (request.timezone() != null && !request.timezone().isBlank()) {
            branch.setTimezone(request.timezone());
        }
        return toBranchResponse(branchOfficeRepository.save(branch));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listDepartments() {
        return departmentRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(OrganizationService::toDepartmentResponse)
                .toList();
    }

    @Transactional
    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {
        if (departmentRepository.existsByCodeIgnoreCase(request.code())) {
            throw new ConflictException("Department code already exists: " + request.code());
        }
        Department department = new Department();
        department.setCode(request.code().toUpperCase());
        department.setName(request.name());
        if (request.parentDepartmentId() != null) {
            Department parent = departmentRepository.findById(request.parentDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", request.parentDepartmentId()));
            department.setParentDepartment(parent);
        }
        return toDepartmentResponse(departmentRepository.save(department));
    }

    @Transactional(readOnly = true)
    public List<JobPositionResponse> listPositions() {
        return jobPositionRepository.findAllByActiveTrueOrderByTitleAsc().stream()
                .map(OrganizationService::toPositionResponse)
                .toList();
    }

    @Transactional
    public JobPositionResponse createPosition(CreateJobPositionRequest request) {
        if (jobPositionRepository.existsByCodeIgnoreCase(request.code())) {
            throw new ConflictException("Job position code already exists: " + request.code());
        }
        JobPosition position = new JobPosition();
        position.setCode(request.code().toUpperCase());
        position.setTitle(request.title());
        position.setLevelName(request.levelName());
        position.setGradeBand(request.gradeBand());
        return toPositionResponse(jobPositionRepository.save(position));
    }

    private static BranchResponse toBranchResponse(BranchOffice branch) {
        return new BranchResponse(
                branch.getId(),
                branch.getCode(),
                branch.getName(),
                branch.getCity(),
                branch.getAddress(),
                branch.getTimezone(),
                branch.isActive()
        );
    }

    private static DepartmentResponse toDepartmentResponse(Department department) {
        Department parent = department.getParentDepartment();
        return new DepartmentResponse(
                department.getId(),
                department.getCode(),
                department.getName(),
                parent != null ? parent.getId() : null,
                parent != null ? parent.getName() : null,
                department.isActive()
        );
    }

    private static JobPositionResponse toPositionResponse(JobPosition pos) {
        return new JobPositionResponse(
                pos.getId(),
                pos.getCode(),
                pos.getTitle(),
                pos.getLevelName(),
                pos.getGradeBand(),
                pos.isActive()
        );
    }
}

