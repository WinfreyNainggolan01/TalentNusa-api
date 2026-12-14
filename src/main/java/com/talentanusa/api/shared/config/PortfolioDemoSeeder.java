package com.talentanusa.api.shared.config;

import com.talentanusa.api.modules.engagement.domain.Announcement;
import com.talentanusa.api.modules.engagement.domain.CoreValue;
import com.talentanusa.api.modules.engagement.domain.RecognitionEntry;
import com.talentanusa.api.modules.engagement.repository.AnnouncementRepository;
import com.talentanusa.api.modules.engagement.repository.RecognitionRepository;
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
import com.talentanusa.api.modules.talent.domain.Applicant;
import com.talentanusa.api.modules.talent.domain.JobOpening;
import com.talentanusa.api.modules.talent.domain.PipelineStage;
import com.talentanusa.api.modules.talent.repository.ApplicantRepository;
import com.talentanusa.api.modules.talent.repository.JobOpeningRepository;
import com.talentanusa.api.modules.workforce.domain.Employee;
import com.talentanusa.api.modules.workforce.domain.EmploymentType;
import com.talentanusa.api.modules.workforce.repository.EmployeeRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Populates demo accounts and sample HRIS records once on an empty database for portfolio evaluation.
 */
@Component
@RequiredArgsConstructor
public class PortfolioDemoSeeder implements ApplicationRunner {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final BranchOfficeRepository branchRepository;
    private final DepartmentRepository departmentRepository;
    private final JobPositionRepository positionRepository;
    private final EmployeeRepository employeeRepository;
    private final JobOpeningRepository openingRepository;
    private final ApplicantRepository applicantRepository;
    private final AnnouncementRepository announcementRepository;
    private final RecognitionRepository recognitionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (accountRepository.count() > 0) {
            return;
        }

        Role adminRole = roleRepository.findByCode(RoleCode.ADMIN).orElseThrow();
        Role hrRole = roleRepository.findByCode(RoleCode.HR_MANAGER).orElseThrow();
        Role employeeRole = roleRepository.findByCode(RoleCode.EMPLOYEE).orElseThrow();

        BranchOffice jkt = branchRepository.findAll().get(0);
        BranchOffice bdg = branchRepository.findAll().size() > 1 ? branchRepository.findAll().get(1) : jkt;
        List<Department> departments = departmentRepository.findAll();
        Department peopleDept = departments.get(0);
        Department engDept = departments.size() > 1 ? departments.get(1) : peopleDept;
        List<JobPosition> positions = positionRepository.findAll();
        JobPosition hrPos = positions.get(0);
        JobPosition bePos = positions.size() > 1 ? positions.get(1) : hrPos;

        String defaultHash = passwordEncoder.encode("Password123!");

        Account hrAccount = createAccount("hr.admin@talentanusa.id", "Rina Kartika", defaultHash, Set.of(adminRole, hrRole, employeeRole));
        Account empAccount = createAccount("budi.santoso@talentanusa.id", "Budi Santoso", defaultHash, Set.of(employeeRole));

        Employee hrEmp = createEmployee(hrAccount, "TN-0001", "Rina Kartika", "hr.admin@talentanusa.id", jkt, peopleDept, hrPos, null, LocalDate.of(2023, 1, 10));
        Employee engEmp = createEmployee(empAccount, "TN-0002", "Budi Santoso", "budi.santoso@talentanusa.id", bdg, engDept, bePos, hrEmp, LocalDate.of(2024, 3, 4));

        JobOpening opening = new JobOpening();
        opening.setRequisitionCode("REQ-2026-001");
        opening.setTitle("Java Spring Boot Engineer");
        opening.setDepartment(engDept);
        opening.setBranch(bdg);
        opening.setEmploymentType(EmploymentType.PERMANENT);
        opening.setHeadcount(2);
        opening.setClosingDate(LocalDate.now().plusMonths(1));
        opening.setDescription("Build scalable HRIS microservices and REST APIs using Java 17 and Spring Boot 3.");
        openingRepository.save(opening);

        Applicant applicant = new Applicant();
        applicant.setOpening(opening);
        applicant.setFullName("Dewi Lestari");
        applicant.setEmail("dewi.lestari@example.com");
        applicant.setPhone("+62-812-3456-7890");
        applicant.setSource("LINKEDIN");
        applicant.setStage(PipelineStage.INTERVIEW);
        applicant.setAssessmentScore(88);
        applicant.setReviewerNotes("Strong Spring Data JPA and PostgreSQL modeling skills.");
        applicantRepository.save(applicant);

        Announcement announcement = new Announcement();
        announcement.setTitle("Welcome to TalentaNusa HRIS Portal");
        announcement.setCategory("PEOPLE");
        announcement.setPinned(true);
        announcement.setContent("Daily clock-in is open via web and mobile channels. Remember to recognize teammates living our core values.");
        announcementRepository.save(announcement);

        RecognitionEntry recognition = new RecognitionEntry();
        recognition.setSender(hrEmp);
        recognition.setRecipient(engEmp);
        recognition.setCoreValue(CoreValue.EXCELLENCE);
        recognition.setPoints(50);
        recognition.setMessage("Outstanding API design and clean Flyway schema migration delivery.");
        recognitionRepository.save(recognition);
    }

    private Account createAccount(String email, String fullName, String passwordHash, Set<Role> roles) {
        Account account = new Account();
        account.setEmail(email);
        account.setFullName(fullName);
        account.setPasswordHash(passwordHash);
        account.setRoles(roles);
        return accountRepository.save(account);
    }

    private Employee createEmployee(
            Account account,
            String code,
            String fullName,
            String email,
            BranchOffice branch,
            Department department,
            JobPosition position,
            Employee manager,
            LocalDate joinDate
    ) {
        Employee employee = new Employee();
        employee.setAccount(account);
        employee.setEmployeeCode(code);
        employee.setFullName(fullName);
        employee.setWorkEmail(email);
        employee.setBranch(branch);
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setManager(manager);
        employee.setEmploymentType(EmploymentType.PERMANENT);
        employee.setJoinDate(joinDate);
        return employeeRepository.save(employee);
    }
}

