package com.talentanusa.api.modules.talent.repository;

import com.talentanusa.api.modules.talent.domain.Applicant;
import com.talentanusa.api.modules.talent.domain.PipelineStage;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicantRepository extends JpaRepository<Applicant, UUID> {
    Page<Applicant> findAllByOpeningId(UUID openingId, Pageable pageable);
    Page<Applicant> findAllByOpeningIdAndStage(UUID openingId, PipelineStage stage, Pageable pageable);
    long countByStageNotIn(java.util.Collection<PipelineStage> stages);
}

