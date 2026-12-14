package com.talentanusa.api.modules.engagement.repository;

import com.talentanusa.api.modules.engagement.domain.RecognitionEntry;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RecognitionRepository extends JpaRepository<RecognitionEntry, UUID> {

    Page<RecognitionEntry> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("""
            select r.recipient.id, r.recipient.employeeCode, r.recipient.fullName,
                   r.recipient.department.name, sum(r.points)
            from RecognitionEntry r
            group by r.recipient.id, r.recipient.employeeCode, r.recipient.fullName, r.recipient.department.name
            order by sum(r.points) desc
            """)
    List<Object[]> findLeaderboardRows(Pageable pageable);
}

