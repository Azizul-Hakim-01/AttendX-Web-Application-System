package com.attendance.dto;

public record AttendanceAnalyticsDTO(
        Long studentId,
        String studentName,
        String rollNo,
        Long subjectId,
        String subjectName,
        long totalClasses,
        long presentClasses,
        long absentClasses,
        double attendancePercentage,
        boolean lowAttendance
) {
}
