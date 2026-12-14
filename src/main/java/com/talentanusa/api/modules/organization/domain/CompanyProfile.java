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
@Table(name = "company_profiles", schema = "org")
public class CompanyProfile extends BaseAuditEntity {

    @Column(name = "legal_name", nullable = false, length = 150)
    private String legalName;

    @Column(name = "short_code", nullable = false, unique = true, length = 20)
    private String shortCode;

    @Column(name = "tax_id_number", length = 40)
    private String taxIdNumber;

    @Column(name = "industry", length = 80)
    private String industry;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "phone", length = 40)
    private String phone;

    @Column(name = "headquarters_address", length = 255)
    private String headquartersAddress;
}

