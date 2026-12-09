package com.attendance.controller;

import com.attendance.dto.EnrollmentResponse;
import com.attendance.service.AccessControlService;
import com.attendance.service.EnrollmentService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "https://attendance-management-system-pink.vercel.app"
})
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(
            EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    // Admin enrolls a student in a subject.
    @PostMapping("/student/{studentId}/subject/{subjectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public EnrollmentResponse enrollStudent(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {

        return enrollmentService.enrollStudent(studentId, subjectId);
    }

    // Admin and assigned faculty can view a subject's enrolled students.
    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("@accessControlService.canAccessSubject(#subjectId)")
    public List<EnrollmentResponse> getEnrollmentsBySubject(
            @PathVariable Long subjectId) {

        return enrollmentService.getEnrollmentsBySubject(subjectId);
    }

    // Admin, authorized faculty, and the student themselves
    // can view a student's enrollments.
    @GetMapping("/student/{studentId}")
    @PreAuthorize("@accessControlService.canAccessStudent(#studentId)")
    public List<EnrollmentResponse> getEnrollmentsByStudent(
            @PathVariable Long studentId) {

        return enrollmentService.getEnrollmentsByStudent(studentId);
    }

    // Only Admin can remove an enrollment.
    @DeleteMapping("/student/{studentId}/subject/{subjectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public String removeEnrollment(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {

        enrollmentService.removeEnrollment(studentId, subjectId);

        return "Student enrollment removed successfully.";
    }

    // Only Admin can view recently deleted enrollments.
    @GetMapping("/recently-deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public List<EnrollmentResponse> getRecentlyDeletedEnrollments() {
        return enrollmentService.getRecentlyDeletedEnrollments();
    }

    // Only Admin can restore an enrollment.
    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public EnrollmentResponse restoreEnrollment(@PathVariable Long id) {
        return enrollmentService.restoreEnrollment(id);
    }

}
