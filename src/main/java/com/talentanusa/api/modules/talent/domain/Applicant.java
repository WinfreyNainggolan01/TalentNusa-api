package com.talentanusa.api.modules.talent.domain;

import com.talentanusa.api.shared.domain.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "applicants", schema = "talent")
public class Applicant extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opening_id", nullable = false)
    private JobOpening opening;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "phone", length = 40)
    private String phone;

    @Column(name = "source", length = 60)
    private String source = "CAREER_PORTAL";

    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false, length = 30)
    private PipelineStage stage = PipelineStage.APPLIED;

    @Column(name = "assessment_score")
    private Integer assessmentScore;

    @Column(name = "reviewer_notes", length = 500)
    private String reviewerNotes;

    @Column(name = "applied_at", nullable = false)
    private Instant appliedAt = Instant.now();
}

