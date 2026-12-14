package com.talentanusa.api.modules.identity.repository;

import com.talentanusa.api.modules.identity.domain.Role;
import com.talentanusa.api.modules.identity.domain.RoleCode;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByCode(RoleCode code);
}

