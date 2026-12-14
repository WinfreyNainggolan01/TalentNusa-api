package com.talentanusa.api.modules.attendance.api;

import com.talentanusa.api.modules.attendance.domain.AttendanceStatus;
import com.talentanusa.api.modules.attendance.domain.WorkChannel;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class AttendanceDtos {

    private AttendanceDtos() {
    }

    public record ClockActionRequest(
            WorkChannel channel,
            @Size(max = 255) String notes
    ) {
    }

    public record AttendanceResponse(
            UUID id,
            UUID employeeId,
            String employeeCode,
            String employeeName,
            LocalDate workDate,
            OffsetDateTime clockInAt,
            OffsetDateTime clockOutAt,
            WorkChannel channel,
            AttendanceStatus status,
            Integer lateMinutes,
            Integer earlyLeaveMinutes,
            String notes
    ) {
    }

    public record DailyAttendanceSummary(
            LocalDate date,
            long presentCount,
            long lateCount,
            long totalRecorded
    ) {
    }
}

