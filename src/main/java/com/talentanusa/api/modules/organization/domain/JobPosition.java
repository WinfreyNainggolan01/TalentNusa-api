package com.talentanusa.api.modules.organization.domain;

import com.talentanusa.api.shared.domain.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "job_positions", schema = "org")
public class JobPosition extends BaseAuditEntity {

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "level_name", nullable = false, length = 50)
    private String levelName;

    @Column(name = "grade_band", length = 20)
    private String gradeBand;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}

