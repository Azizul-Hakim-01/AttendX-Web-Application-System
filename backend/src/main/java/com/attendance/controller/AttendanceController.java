package com.attendance.controller;

import com.attendance.dto.AttendanceRequest;
import com.attendance.dto.BulkAttendanceRequest;
import com.attendance.entity.Attendance;
import com.attendance.entity.Student;
import com.attendance.repository.StudentRepository;
import com.attendance.service.AttendanceService;
import com.attendance.service.AccessControlService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "https://attendance-management-system-pink.vercel.app"
})
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final AccessControlService accessControlService;
    private final StudentRepository studentRepository;

    public AttendanceController(
            AttendanceService attendanceService,
            AccessControlService accessControlService,
            StudentRepository studentRepository) {

        this.attendanceService = attendanceService;
        this.accessControlService = accessControlService;
        this.studentRepository = studentRepository;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public Attendance createAttendance(
            @RequestBody AttendanceRequest request) {

        if (!accessControlService.canAccessStudentInSubject(
                request.getStudentId(),
                request.getSubjectId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to mark attendance for this student and subject.");
        }

        return attendanceService.markAttendance(
                request.getStudentId(),
                request.getSubjectId(),
                request.getStatus());
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public List<Attendance> saveBulkAttendance(
            @RequestBody BulkAttendanceRequest request) {

        if (request == null || request.getSubjectId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A subject is required.");
        }

        if (!accessControlService.canAccessSubject(request.getSubjectId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to mark attendance for this subject.");
        }

        return attendanceService.saveBulkAttendance(
                request.getSubjectId(),
                request.getAttendanceDate(),
                request.getPresentStudentIds());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Attendance> getAllAttendance() {
        return attendanceService.getAllAttendance();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Attendance> getMyAttendance(
            Authentication authentication) {

        Student student = studentRepository
                .findByEmailAndDeletedFalse(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found for this account."));

        return attendanceService.getStudentAttendance(student.getId());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@accessControlService.canAccessAttendance(#id)")
    public String deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return "Attendance deleted successfully";
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("@accessControlService.canAccessStudent(#studentId)")
    public List<Attendance> getStudentAttendance(
            @PathVariable Long studentId) {

        return accessControlService
                .getAccessibleStudentAttendance(studentId);
    }

    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("@accessControlService.canAccessSubject(#subjectId)")
    public List<Attendance> getSubjectAttendance(
            @PathVariable Long subjectId) {

        return attendanceService.getSubjectAttendance(subjectId);
    }

    @GetMapping("/subject/{subjectId}/date")
    @PreAuthorize("@accessControlService.canAccessSubject(#subjectId)")
    public List<Attendance> getSubjectAttendanceByDate(
            @PathVariable Long subjectId,
            @RequestParam LocalDate attendanceDate) {

        return attendanceService.getSubjectAttendanceByDate(
                subjectId, attendanceDate);
    }

    @GetMapping("/percentage/{studentId}")
    @PreAuthorize("@accessControlService.canAccessStudent(#studentId)")
    public double getAttendancePercentage(
            @PathVariable Long studentId) {

        if (accessControlService.isFaculty()) {
            return attendanceService
                    .calculateAttendancePercentageFromRecords(
                            accessControlService.getAccessibleStudentAttendance(studentId));
        }

        return attendanceService.calculateAttendancePercentage(studentId);
    }

    @GetMapping("/low/{studentId}")
    @PreAuthorize("@accessControlService.canAccessStudent(#studentId)")
    public boolean isLowAttendance(@PathVariable Long studentId) {

        if (accessControlService.isFaculty()) {
            return attendanceService.isLowAttendanceFromRecords(
                    accessControlService.getAccessibleStudentAttendance(studentId));
        }

        return attendanceService.isLowAttendance(studentId);
    }

    @GetMapping("/required/{studentId}")
    @PreAuthorize("@accessControlService.canAccessStudent(#studentId)")
    public int classesNeeded(@PathVariable Long studentId) {

        if (accessControlService.isFaculty()) {
            return attendanceService.classesNeededForSafeAttendanceFromRecords(
                    accessControlService.getAccessibleStudentAttendance(studentId));
        }

        return attendanceService.classesNeededForSafeAttendance(studentId);
    }

    @GetMapping("/recently-deleted")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public List<Attendance> getRecentlyDeletedAttendance() {
        return attendanceService.getRecentlyDeletedAttendance();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("@accessControlService.canRestoreAttendance(#id)")
    public Attendance restoreAttendance(@PathVariable Long id) {
        return attendanceService.restoreAttendance(id);
    }
}
