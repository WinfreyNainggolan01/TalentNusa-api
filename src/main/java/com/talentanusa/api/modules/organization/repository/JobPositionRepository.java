package com.talentanusa.api.modules.organization.repository;

import com.talentanusa.api.modules.organization.domain.JobPosition;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobPositionRepository extends JpaRepository<JobPosition, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    List<JobPosition> findAllByActiveTrueOrderByTitleAsc();
}

