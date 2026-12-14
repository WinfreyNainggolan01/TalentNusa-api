package com.talentanusa.api.modules.talent.repository;

import com.talentanusa.api.modules.talent.domain.JobOpening;
import com.talentanusa.api.modules.talent.domain.OpeningStatus;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobOpeningRepository extends JpaRepository<JobOpening, UUID> {
    boolean existsByRequisitionCodeIgnoreCase(String requisitionCode);
    Page<JobOpening> findAllByStatus(OpeningStatus status, Pageable pageable);
    long countByStatus(OpeningStatus status);
}

