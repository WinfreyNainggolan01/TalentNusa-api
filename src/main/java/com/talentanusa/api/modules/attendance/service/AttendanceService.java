package com.talentanusa.api.modules.attendance.service;

import com.talentanusa.api.modules.attendance.api.AttendanceDtos.AttendanceResponse;
import com.talentanusa.api.modules.attendance.api.AttendanceDtos.ClockActionRequest;
import com.talentanusa.api.modules.attendance.api.AttendanceDtos.DailyAttendanceSummary;
import com.talentanusa.api.modules.attendance.domain.AttendanceRecord;
import com.talentanusa.api.modules.attendance.domain.AttendanceStatus;
import com.talentanusa.api.modules.attendance.domain.WorkChannel;
import com.talentanusa.api.modules.attendance.repository.AttendanceRepository;
import com.talentanusa.api.modules.workforce.domain.Employee;
import com.talentanusa.api.modules.workforce.repository.EmployeeRepository;
import com.talentanusa.api.shared.api.PageResponse;
import com.talentanusa.api.shared.exception.BusinessRuleException;
import com.talentanusa.api.shared.exception.ConflictException;
import com.talentanusa.api.shared.exception.ResourceNotFoundException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Jakarta");

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public AttendanceResponse clockIn(UUID accountId, ClockActionRequest request) {
        Employee employee = employeeRepository.findByAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee for account", accountId));

        ZoneId zone = ZoneId.of(employee.getBranch().getTimezone());
        OffsetDateTime now = OffsetDateTime.now(zone);
        LocalDate today = now.toLocalDate();

        if (attendanceRepository.findByEmployeeIdAndWorkDate(employee.getId(), today).isPresent()) {
            throw new ConflictException("You have already clocked in today");
        }

        AttendanceRecord record = new AttendanceRecord();
        record.setEmployee(employee);
        record.setWorkDate(today);
        record.setClockInAt(now);
        record.setChannel(request != null && request.channel() != null ? request.channel() : WorkChannel.WEB);
        record.setNotes(request != null ? request.notes() : null);

        int lateMinutes = calculatePositiveMinutes(record.getScheduledIn(), now.toLocalTime());
        record.setLateMinutes(lateMinutes);
        record.setStatus(lateMinutes > 0 ? AttendanceStatus.LATE : AttendanceStatus.PRESENT);

        return toResponse(attendanceRepository.save(record));
    }

    @Transactional
    public AttendanceResponse clockOut(UUID accountId, ClockActionRequest request) {
        Employee employee = employeeRepository.findByAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee for account", accountId));

        ZoneId zone = ZoneId.of(employee.getBranch().getTimezone());
        OffsetDateTime now = OffsetDateTime.now(zone);
        LocalDate today = now.toLocalDate();

        AttendanceRecord record = attendanceRepository.findByEmployeeIdAndWorkDate(employee.getId(), today)
                .orElseThrow(() -> new BusinessRuleException("Cannot clock out before clocking in"));

        if (record.getClockOutAt() != null) {
            throw new ConflictException("You have already clocked out today");
        }

        record.setClockOutAt(now);
        record.setEarlyLeaveMinutes(calculatePositiveMinutes(now.toLocalTime(), record.getScheduledOut()));
        if (request != null && request.notes() != null && !request.notes().isBlank()) {
            record.setNotes(request.notes());
        }

        return toResponse(attendanceRepository.save(record));
    }

    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponse> myHistory(
            UUID accountId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    ) {
        Employee employee = employeeRepository.findByAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee for account", accountId));
        LocalDate end = to != null ? to : LocalDate.now(DEFAULT_ZONE);
        LocalDate start = from != null ? from : end.minusDays(30);

        return PageResponse.from(
                attendanceRepository
                        .findAllByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employee.getId(), start, end, pageable)
                        .map(AttendanceService::toResponse)
        );
    }

    @Transactional(readOnly = true)
    public DailyAttendanceSummary dailySummary(LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now(DEFAULT_ZONE);
        long present = attendanceRepository.countByWorkDateAndStatus(target, AttendanceStatus.PRESENT);
        long late = attendanceRepository.countByWorkDateAndStatus(target, AttendanceStatus.LATE);
        return new DailyAttendanceSummary(target, present, late, present + late);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> dailyRecords(LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now(DEFAULT_ZONE);
        return attendanceRepository.findAllByWorkDateOrderByClockInAtAsc(target).stream()
                .map(AttendanceService::toResponse)
                .toList();
    }

    private static int calculatePositiveMinutes(LocalTime start, LocalTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        return (int) Math.max(0, minutes);
    }

    private static AttendanceResponse toResponse(AttendanceRecord record) {
        return new AttendanceResponse(
                record.getId(),
                record.getEmployee().getId(),
                record.getEmployee().getEmployeeCode(),
                record.getEmployee().getFullName(),
                record.getWorkDate(),
                record.getClockInAt(),
                record.getClockOutAt(),
                record.getChannel(),
                record.getStatus(),
                record.getLateMinutes(),
                record.getEarlyLeaveMinutes(),
                record.getNotes()
        );
    }
}

