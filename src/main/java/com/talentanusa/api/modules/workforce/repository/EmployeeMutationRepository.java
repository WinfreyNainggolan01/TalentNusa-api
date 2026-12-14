package com.talentanusa.api.modules.workforce.repository;

import com.talentanusa.api.modules.workforce.domain.EmployeeMutation;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeMutationRepository extends JpaRepository<EmployeeMutation, UUID> {
    List<EmployeeMutation> findAllByEmployeeIdOrderByEffectiveDateDesc(UUID employeeId);
}

