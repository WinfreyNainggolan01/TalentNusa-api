package com.talentanusa.api.modules.talent.domain;

import com.talentanusa.api.modules.organization.domain.BranchOffice;
import com.talentanusa.api.modules.organization.domain.Department;
import com.talentanusa.api.modules.workforce.domain.EmploymentType;
import com.talentanusa.api.shared.domain.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "job_openings", schema = "talent")
public class JobOpening extends BaseAuditEntity {

    @Column(name = "requisition_code", nullable = false, unique = true, length = 30)
    private String requisitionCode;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private BranchOffice branch;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 30)
    private EmploymentType employmentType = EmploymentType.PERMANENT;

    @Column(name = "headcount", nullable = false)
    private int headcount = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OpeningStatus status = OpeningStatus.OPEN;

    @Column(name = "closing_date")
    private LocalDate closingDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}

