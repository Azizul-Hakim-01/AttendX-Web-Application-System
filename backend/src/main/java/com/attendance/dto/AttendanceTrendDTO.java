package com.attendance.dto;

import java.time.LocalDate;

public record AttendanceTrendDTO(
        LocalDate date,
        long totalClasses,
        long presentClasses,
        double attendancePercentage
) {
}