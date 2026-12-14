package com.talentanusa.api.modules.engagement.service;

import com.talentanusa.api.modules.engagement.api.EngagementDtos.AnnouncementResponse;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.CreateAnnouncementRequest;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.CreateRecognitionRequest;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.LeaderboardEntry;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.RecognitionResponse;
import com.talentanusa.api.modules.engagement.domain.Announcement;
import com.talentanusa.api.modules.engagement.domain.RecognitionEntry;
import com.talentanusa.api.modules.engagement.repository.AnnouncementRepository;
import com.talentanusa.api.modules.engagement.repository.RecognitionRepository;
import com.talentanusa.api.modules.workforce.domain.Employee;
import com.talentanusa.api.modules.workforce.repository.EmployeeRepository;
import com.talentanusa.api.shared.api.PageResponse;
import com.talentanusa.api.shared.exception.BusinessRuleException;
import com.talentanusa.api.shared.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EngagementService {

    private final AnnouncementRepository announcementRepository;
    private final RecognitionRepository recognitionRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public PageResponse<AnnouncementResponse> listAnnouncements(Pageable pageable) {
        return PageResponse.from(
                announcementRepository.findAllByOrderByPinnedDescPublishedAtDesc(pageable)
                        .map(EngagementService::toAnnouncementResponse)
        );
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(CreateAnnouncementRequest request) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title());
        announcement.setCategory(
                request.category() != null && !request.category().isBlank()
                        ? request.category().toUpperCase()
                        : "GENERAL"
        );
        announcement.setContent(request.content());
        announcement.setPinned(request.pinned());
        return toAnnouncementResponse(announcementRepository.save(announcement));
    }

    @Transactional(readOnly = true)
    public PageResponse<RecognitionResponse> listRecognitions(Pageable pageable) {
        return PageResponse.from(
                recognitionRepository.findAllByOrderByCreatedAtDesc(pageable)
                        .map(EngagementService::toRecognitionResponse)
        );
    }

    @Transactional
    public RecognitionResponse awardPoints(UUID senderAccountId, CreateRecognitionRequest request) {
        Employee sender = employeeRepository.findByAccountId(senderAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee for account", senderAccountId));
        Employee recipient = employeeRepository.findById(request.recipientEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", request.recipientEmployeeId()));

        if (sender.getId().equals(recipient.getId())) {
            throw new BusinessRuleException("Self-recognition is not allowed");
        }

        RecognitionEntry entry = new RecognitionEntry();
        entry.setSender(sender);
        entry.setRecipient(recipient);
        entry.setCoreValue(request.coreValue());
        entry.setPoints(request.points());
        entry.setMessage(request.message());

        return toRecognitionResponse(recognitionRepository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> leaderboard(int limit) {
        int clamped = Math.max(1, Math.min(limit, 50));
        return recognitionRepository.findLeaderboardRows(PageRequest.of(0, clamped)).stream()
                .map(row -> new LeaderboardEntry(
                        (UUID) row[0],
                        (String) row[1],
                        (String) row[2],
                        (String) row[3],
                        ((Number) row[4]).longValue()
                ))
                .toList();
    }

    public static AnnouncementResponse toAnnouncementResponse(Announcement a) {
        return new AnnouncementResponse(
                a.getId(),
                a.getTitle(),
                a.getCategory(),
                a.getContent(),
                a.isPinned(),
                a.getPublishedAt()
        );
    }

    private static RecognitionResponse toRecognitionResponse(RecognitionEntry r) {
        return new RecognitionResponse(
                r.getId(),
                r.getSender().getFullName(),
                r.getRecipient().getFullName(),
                r.getCoreValue(),
                r.getPoints(),
                r.getMessage(),
                r.getCreatedAt()
        );
    }
}

