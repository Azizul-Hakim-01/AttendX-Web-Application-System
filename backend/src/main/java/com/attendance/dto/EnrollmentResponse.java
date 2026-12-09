package com.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EnrollmentResponse {

    private Long enrollmentId;

    private Long studentId;
    private String rollNo;
    private String studentName;
    private String studentEmail;

    private Long subjectId;
    private String subjectName;
}
