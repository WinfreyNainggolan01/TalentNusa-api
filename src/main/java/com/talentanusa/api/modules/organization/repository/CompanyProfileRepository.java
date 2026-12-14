package com.talentanusa.api.modules.organization.repository;

import com.talentanusa.api.modules.organization.domain.CompanyProfile;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyProfileRepository extends JpaRepository<CompanyProfile, UUID> {
}

