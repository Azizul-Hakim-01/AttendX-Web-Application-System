package com.attendance.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class BulkAttendanceRequest {
    private Long subjectId;
    private LocalDate attendanceDate;
    private List<Long> presentStudentIds;
}
