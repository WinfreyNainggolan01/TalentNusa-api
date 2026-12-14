package com.talentanusa.api.modules.workforce.repository;

import com.talentanusa.api.modules.workforce.domain.Employee;
import com.talentanusa.api.modules.workforce.domain.EmploymentStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    boolean existsByWorkEmailIgnoreCase(String workEmail);

    Optional<Employee> findByAccountId(UUID accountId);

    long countByStatus(EmploymentStatus status);
}

