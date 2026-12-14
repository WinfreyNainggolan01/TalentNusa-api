package com.talentanusa.api.modules.organization.repository;

import com.talentanusa.api.modules.organization.domain.Department;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    List<Department> findAllByActiveTrueOrderByNameAsc();
}

