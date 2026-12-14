package com.talentanusa.api.modules.attendance.repository;

import com.talentanusa.api.modules.attendance.domain.AttendanceRecord;
import com.talentanusa.api.modules.attendance.domain.AttendanceStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, UUID> {

    Optional<AttendanceRecord> findByEmployeeIdAndWorkDate(UUID employeeId, LocalDate workDate);

    Page<AttendanceRecord> findAllByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(
            UUID employeeId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );

    List<AttendanceRecord> findAllByWorkDateOrderByClockInAtAsc(LocalDate workDate);

    long countByWorkDateAndStatus(LocalDate workDate, AttendanceStatus status);
}

