package com.talentanusa.api.modules.engagement.domain;

import com.talentanusa.api.modules.workforce.domain.Employee;
import com.talentanusa.api.shared.domain.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "recognition_entries", schema = "engagement")
public class RecognitionEntry extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_employee_id", nullable = false)
    private Employee sender;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_employee_id", nullable = false)
    private Employee recipient;

    @Enumerated(EnumType.STRING)
    @Column(name = "core_value", nullable = false, length = 30)
    private CoreValue coreValue;

    @Column(name = "points", nullable = false)
    private int points;

    @Column(name = "message", nullable = false, length = 400)
    private String message;
}

