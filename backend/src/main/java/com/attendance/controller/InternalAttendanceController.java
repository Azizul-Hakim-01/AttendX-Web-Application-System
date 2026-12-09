package com.attendance.controller;

import com.attendance.dto.AttendanceRequest;
import com.attendance.entity.Attendance;
import com.attendance.enums.AttendanceStatus;
import com.attendance.repository.EnrollmentRepository;
import com.attendance.service.AttendanceService;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/internal/attendance")
@PreAuthorize("hasRole('INTERNAL_SERVICE')")
public class InternalAttendanceController {

    private final AttendanceService attendanceService;
    private final EnrollmentRepository enrollmentRepository;

    public InternalAttendanceController(
            AttendanceService attendanceService,
            EnrollmentRepository enrollmentRepository) {
        this.attendanceService = attendanceService;
        this.enrollmentRepository = enrollmentRepository;
    }

    @PostMapping("/face-verified")
    public Attendance markFaceVerifiedAttendance(
            @RequestBody AttendanceRequest request) {

        if (request.getStudentId() == null ||
                request.getSubjectId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID and subject ID are required."
            );
        }

        boolean enrolled =
                enrollmentRepository.existsByStudent_IdAndSubject_Id(
                        request.getStudentId(),
                        request.getSubjectId()
                );

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Student is not enrolled in this subject."
            );
        }

        return attendanceService.markAttendance(
                request.getStudentId(),
                request.getSubjectId(),
                AttendanceStatus.PRESENT
        );
    }
}
