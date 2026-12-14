package com.talentanusa.api.modules.dashboard.api;

import com.talentanusa.api.modules.attendance.domain.AttendanceStatus;
import com.talentanusa.api.modules.attendance.repository.AttendanceRepository;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.AnnouncementResponse;
import com.talentanusa.api.modules.engagement.repository.AnnouncementRepository;
import com.talentanusa.api.modules.engagement.service.EngagementService;
import com.talentanusa.api.modules.talent.domain.OpeningStatus;
import com.talentanusa.api.modules.talent.domain.PipelineStage;
import com.talentanusa.api.modules.talent.repository.ApplicantRepository;
import com.talentanusa.api.modules.talent.repository.JobOpeningRepository;
import com.talentanusa.api.modules.workforce.domain.EmploymentStatus;
import com.talentanusa.api.modules.workforce.repository.EmployeeRepository;
import com.talentanusa.api.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated HR overview metrics")
public class DashboardController {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final JobOpeningRepository openingRepository;
    private final ApplicantRepository applicantRepository;
    private final AnnouncementRepository announcementRepository;

    @GetMapping("/overview")
    @Transactional(readOnly = true)
    @Operation(summary = "Get HR dashboard summary")
    public ApiResponse<DashboardOverviewResponse> overview() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Jakarta"));
        long activeEmployees = employeeRepository.countByStatus(EmploymentStatus.ACTIVE);
        long presentToday = attendanceRepository.countByWorkDateAndStatus(today, AttendanceStatus.PRESENT);
        long lateToday = attendanceRepository.countByWorkDateAndStatus(today, AttendanceStatus.LATE);
        long openPositions = openingRepository.countByStatus(OpeningStatus.OPEN);
        long activeCandidates = applicantRepository.countByStageNotIn(
                List.of(PipelineStage.HIRED, PipelineStage.REJECTED)
        );
        List<AnnouncementResponse> announcements = announcementRepository
                .findTop5ByOrderByPinnedDescPublishedAtDesc()
                .stream()
                .map(EngagementService::toAnnouncementResponse)
                .toList();

        return ApiResponse.ok(new DashboardOverviewResponse(
                activeEmployees,
                presentToday,
                lateToday,
                openPositions,
                activeCandidates,
                announcements
        ));
    }

    public record DashboardOverviewResponse(
            long activeEmployees,
            long presentToday,
            long lateToday,
            long openJobRequisitions,
            long activeCandidatesInPipeline,
            List<AnnouncementResponse> recentAnnouncements
    ) {
    }
}

