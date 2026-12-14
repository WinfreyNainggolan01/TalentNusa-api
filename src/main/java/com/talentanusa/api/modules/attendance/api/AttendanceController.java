package com.talentanusa.api.modules.attendance.api;

import com.talentanusa.api.modules.attendance.api.AttendanceDtos.AttendanceResponse;
import com.talentanusa.api.modules.attendance.api.AttendanceDtos.ClockActionRequest;
import com.talentanusa.api.modules.attendance.api.AttendanceDtos.DailyAttendanceSummary;
import com.talentanusa.api.modules.attendance.service.AttendanceService;
import com.talentanusa.api.modules.identity.security.AccountPrincipal;
import com.talentanusa.api.shared.api.ApiResponse;
import com.talentanusa.api.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Employee clock-in/clock-out tracking and daily HR summary")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/clock-in")
    @Operation(summary = "Clock in for today")
    public ApiResponse<AttendanceResponse> clockIn(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody(required = false) ClockActionRequest request
    ) {
        return ApiResponse.ok("Clock-in recorded", attendanceService.clockIn(principal.getAccountId(), request));
    }

    @PostMapping("/clock-out")
    @Operation(summary = "Clock out for today")
    public ApiResponse<AttendanceResponse> clockOut(
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @RequestBody(required = false) ClockActionRequest request
    ) {
        return ApiResponse.ok("Clock-out recorded", attendanceService.clockOut(principal.getAccountId(), request));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my attendance history")
    public ApiResponse<PageResponse<AttendanceResponse>> myHistory(
            @AuthenticationPrincipal AccountPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(attendanceService.myHistory(principal.getAccountId(), from, to, pageable));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Get daily attendance summary counts")
    public ApiResponse<DailyAttendanceSummary> dailySummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ApiResponse.ok(attendanceService.dailySummary(date));
    }

    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "List all attendance records for a given date")
    public ApiResponse<List<AttendanceResponse>> dailyRecords(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ApiResponse.ok(attendanceService.dailyRecords(date));
    }
}

