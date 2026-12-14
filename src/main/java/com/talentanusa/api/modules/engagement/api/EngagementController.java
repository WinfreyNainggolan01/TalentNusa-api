package com.talentanusa.api.modules.engagement.api;

import com.talentanusa.api.modules.engagement.api.EngagementDtos.AnnouncementResponse;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.CreateAnnouncementRequest;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.CreateRecognitionRequest;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.LeaderboardEntry;
import com.talentanusa.api.modules.engagement.api.EngagementDtos.RecognitionResponse;
import com.talentanusa.api.modules.engagement.service.EngagementService;
import com.talentanusa.api.modules.identity.security.AccountPrincipal;
import com.talentanusa.api.shared.api.ApiResponse;
import com.talentanusa.api.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/engagement")
@RequiredArgsConstructor
@Tag(name = "Engagement", description = "Company announcements and peer-to-peer recognition points")
public class EngagementController {

    private final EngagementService engagementService;

    @GetMapping("/announcements")
    @Operation(summary = "List company announcements")
    public ApiResponse<PageResponse<AnnouncementResponse>> listAnnouncements(
            @ParameterObject @PageableDefault(size = 10) Pageable pageable
    ) {
        return ApiResponse.ok(engagementService.listAnnouncements(pageable));
    }

    @PostMapping("/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Publish a new company announcement")
    public ApiResponse<AnnouncementResponse> createAnnouncement(
            @Valid @RequestBody CreateAnnouncementRequest request
    ) {
        return ApiResponse.ok("Announcement published", engagementService.createAnnouncement(request));
    }

    @GetMapping("/recognitions")
    @Operation(summary = "List recent peer recognition entries")
    public ApiResponse<PageResponse<RecognitionResponse>> listRecognitions(
            @ParameterObject @PageableDefault(size = 15) Pageable pageable
    ) {
        return ApiResponse.ok(engagementService.listRecognitions(pageable));
    }

    @PostMapping("/recognitions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Send recognition points to a colleague")
    public ApiResponse<RecognitionResponse> awardPoints(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody CreateRecognitionRequest request
    ) {
        return ApiResponse.ok(
                "Recognition sent",
                engagementService.awardPoints(principal.getAccountId(), request)
        );
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Get recognition points leaderboard")
    public ApiResponse<List<LeaderboardEntry>> leaderboard(@RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.ok(engagementService.leaderboard(limit));
    }
}

