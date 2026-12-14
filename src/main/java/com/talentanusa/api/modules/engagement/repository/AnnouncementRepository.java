package com.talentanusa.api.modules.engagement.repository;

import com.talentanusa.api.modules.engagement.domain.Announcement;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnouncementRepository extends JpaRepository<Announcement, UUID> {
    Page<Announcement> findAllByOrderByPinnedDescPublishedAtDesc(Pageable pageable);
    List<Announcement> findTop5ByOrderByPinnedDescPublishedAtDesc();
}

