package com.talentanusa.api.modules.organization.repository;

import com.talentanusa.api.modules.organization.domain.BranchOffice;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchOfficeRepository extends JpaRepository<BranchOffice, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    List<BranchOffice> findAllByActiveTrueOrderByNameAsc();
}

