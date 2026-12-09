package com.attendance.dto;

import java.util.List;

public record AnalyticsResponseDTO(
        AnalyticsSummaryDTO summary,
        List<AttendanceAnalyticsDTO> subjectBreakdown,
        List<AttendanceAnalyticsDTO> studentBreakdown,
        List<AttendanceTrendDTO> trends
) {
}