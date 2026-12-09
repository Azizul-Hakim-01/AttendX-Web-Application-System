package com.attendance.dto;

import com.attendance.entity.Student;

public record InternalStudentResponse(
        Long id,
        String name,
        String email,
        String faceEnrollmentStatus
) {
    public static InternalStudentResponse from(Student student) {
        return new InternalStudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getFaceEnrollmentStatus()
        );
    }
}
