package com.attendance.dto;

public record AnalyticsSummaryDTO(
        long totalStudents,
        long totalClasses,
        long presentClasses,
        long absentClasses,
        double attendancePercentage,
        long lowAttendanceCount
) {
}
