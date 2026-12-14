package com.talentanusa.api.modules.workforce.service;

import com.talentanusa.api.modules.identity.domain.Account;
import com.talentanusa.api.modules.identity.domain.Role;
import com.talentanusa.api.modules.identity.domain.RoleCode;
import com.talentanusa.api.modules.identity.repository.AccountRepository;
import com.talentanusa.api.modules.identity.repository.RoleRepository;
import com.talentanusa.api.modules.organization.domain.BranchOffice;
import com.talentanusa.api.modules.organization.domain.Department;
import com.talentanusa.api.modules.organization.domain.JobPosition;
import com.talentanusa.api.modules.organization.repository.BranchOfficeRepository;
import com.talentanusa.api.modules.organization.repository.DepartmentRepository;
import com.talentanusa.api.modules.organization.repository.JobPositionRepository;
import com.talentanusa.api.modules.workforce.api.WorkforceDtos.CreateEmployeeRequest;
import com.talentanusa.api.modules.workforce.api.WorkforceDtos.EmployeeResponse;
import com.talentanusa.api.modules.workforce.api.WorkforceDtos.MutateEmployeeRequest;
import com.talentanusa.api.modules.workforce.api.WorkforceDtos.MutationResponse;
import com.talentanusa.api.modules.workforce.domain.Employee;
import com.talentanusa.api.modules.workforce.domain.EmployeeMutation;
import com.talentanusa.api.modules.workforce.domain.EmploymentStatus;
import com.talentanusa.api.modules.workforce.repository.EmployeeMutationRepository;
import com.talentanusa.api.modules.workforce.repository.EmployeeRepository;
import com.talentanusa.api.modules.workforce.repository.EmployeeSpecification;
import com.talentanusa.api.shared.api.PageResponse;
import com.talentanusa.api.shared.exception.ConflictException;
import com.talentanusa.api.shared.exception.ResourceNotFoundException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkforceService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMutationRepository mutationRepository;
    private final BranchOfficeRepository branchRepository;
    private final DepartmentRepository departmentRepository;
    private final JobPositionRepository positionRepository;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> listEmployees(
            String keyword,
            UUID departmentId,
            UUID branchId,
            EmploymentStatus status,
            Pageable pageable
    ) {
        Page<EmployeeResponse> page = employeeRepository
                .findAll(EmployeeSpecification.filter(keyword, departmentId, branchId, status), pageable)
                .map(WorkforceService::toResponse);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return toResponse(employee);
    }

    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        if (employeeRepository.existsByEmployeeCodeIgnoreCase(request.employeeCode())) {
            throw new ConflictException("Employee code already exists: " + request.employeeCode());
        }
        if (employeeRepository.existsByWorkEmailIgnoreCase(request.workEmail())) {
            throw new ConflictException("Work email already exists: " + request.workEmail());
        }

        BranchOffice branch = branchRepository.findById(request.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("BranchOffice", request.branchId()));
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.departmentId()));
        JobPosition position = positionRepository.findById(request.positionId())
                .orElseThrow(() -> new ResourceNotFoundException("JobPosition", request.positionId()));

        Employee manager = null;
        if (request.managerId() != null) {
            manager = employeeRepository.findById(request.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager", request.managerId()));
        }

        Account linkedAccount = null;
        if (request.createLoginAccount()) {
            if (accountRepository.existsByEmailIgnoreCase(request.workEmail())) {
                throw new ConflictException("Account already exists for email: " + request.workEmail());
            }
            Role employeeRole = roleRepository.findByCode(RoleCode.EMPLOYEE)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", RoleCode.EMPLOYEE));
            String rawPassword = (request.initialPassword() != null && !request.initialPassword().isBlank())
                    ? request.initialPassword()
                    : "Password123!";
            Account account = new Account();
            account.setEmail(request.workEmail().toLowerCase());
            account.setFullName(request.fullName());
            account.setPasswordHash(passwordEncoder.encode(rawPassword));
            account.setRoles(Set.of(employeeRole));
            linkedAccount = accountRepository.save(account);
        }

        Employee employee = new Employee();
        employee.setAccount(linkedAccount);
        employee.setEmployeeCode(request.employeeCode().toUpperCase());
        employee.setFullName(request.fullName());
        employee.setWorkEmail(request.workEmail().toLowerCase());
        employee.setPhoneNumber(request.phoneNumber());
        employee.setBranch(branch);
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setManager(manager);
        employee.setEmploymentType(request.employmentType());
        employee.setJoinDate(request.joinDate());

        return toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public MutationResponse mutateEmployee(UUID employeeId, MutateEmployeeRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));

        BranchOffice toBranch = branchRepository.findById(request.toBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("BranchOffice", request.toBranchId()));
        Department toDepartment = departmentRepository.findById(request.toDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.toDepartmentId()));
        JobPosition toPosition = positionRepository.findById(request.toPositionId())
                .orElseThrow(() -> new ResourceNotFoundException("JobPosition", request.toPositionId()));

        EmployeeMutation mutation = new EmployeeMutation();
        mutation.setEmployee(employee);
        mutation.setMutationType(request.mutationType().toUpperCase());
        mutation.setFromBranch(employee.getBranch());
        mutation.setToBranch(toBranch);
        mutation.setFromDepartment(employee.getDepartment());
        mutation.setToDepartment(toDepartment);
        mutation.setFromPosition(employee.getPosition());
        mutation.setToPosition(toPosition);
        mutation.setEffectiveDate(request.effectiveDate());
        mutation.setReason(request.reason());

        employee.setBranch(toBranch);
        employee.setDepartment(toDepartment);
        employee.setPosition(toPosition);

        employeeRepository.save(employee);
        return toMutationResponse(mutationRepository.save(mutation));
    }

    @Transactional(readOnly = true)
    public List<MutationResponse> listMutations(UUID employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee", employeeId);
        }
        return mutationRepository.findAllByEmployeeIdOrderByEffectiveDateDesc(employeeId).stream()
                .map(WorkforceService::toMutationResponse)
                .toList();
    }

    private static EmployeeResponse toResponse(Employee emp) {
        return new EmployeeResponse(
                emp.getId(),
                emp.getEmployeeCode(),
                emp.getFullName(),
                emp.getWorkEmail(),
                emp.getPhoneNumber(),
                emp.getBranch().getName(),
                emp.getDepartment().getName(),
                emp.getPosition().getTitle(),
                emp.getManager() != null ? emp.getManager().getFullName() : null,
                emp.getEmploymentType(),
                emp.getStatus(),
                emp.getJoinDate()
        );
    }

    private static MutationResponse toMutationResponse(EmployeeMutation m) {
        return new MutationResponse(
                m.getId(),
                m.getMutationType(),
                m.getFromBranch() != null ? m.getFromBranch().getName() : null,
                m.getToBranch() != null ? m.getToBranch().getName() : null,
                m.getFromDepartment() != null ? m.getFromDepartment().getName() : null,
                m.getToDepartment() != null ? m.getToDepartment().getName() : null,
                m.getFromPosition() != null ? m.getFromPosition().getTitle() : null,
                m.getToPosition() != null ? m.getToPosition().getTitle() : null,
                m.getEffectiveDate(),
                m.getReason()
        );
    }
}

