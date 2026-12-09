package com.attendance.service;

import com.attendance.dto.AnalyticsResponseDTO;
import com.attendance.dto.AnalyticsSummaryDTO;
import com.attendance.dto.AttendanceAnalyticsDTO;
import com.attendance.dto.AttendanceTrendDTO;
import com.attendance.entity.Attendance;
import com.attendance.entity.Student;
import com.attendance.entity.Subject;
import com.attendance.enums.AttendanceStatus;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private static final double SAFE_THRESHOLD = 75.0;

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AccessControlService accessControlService;

public AnalyticsService(
        AttendanceRepository attendanceRepository,
        StudentRepository studentRepository,
        EnrollmentRepository enrollmentRepository,
        AccessControlService accessControlService) {

    this.attendanceRepository = attendanceRepository;
    this.studentRepository = studentRepository;
    this.enrollmentRepository = enrollmentRepository;
    this.accessControlService = accessControlService;
}

    public AnalyticsResponseDTO getAnalytics(
            LocalDate startDate,
            LocalDate endDate,
            Long subjectId,
            Long studentId) {

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        List<Subject> accessibleSubjects =
                accessControlService.getAccessibleSubjects();

        Set<Long> accessibleSubjectIds = accessibleSubjects.stream()
                .map(Subject::getId)
                .collect(Collectors.toSet());

        if (subjectId != null
                && !accessibleSubjectIds.contains(subjectId)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN,
                    "You cannot access this subject.");
        }

        List<Attendance> records;

        if (accessControlService.isStudent()) {

            String email = accessControlService.getCurrentEmail();

            Student ownStudent = studentRepository.findByEmailAndDeletedFalse(email)
                    .orElseThrow(() ->
                            new org.springframework.web.server.ResponseStatusException(
                                    org.springframework.http.HttpStatus.NOT_FOUND,
                                    "Student profile not found."));

            if (studentId != null
                    && !studentId.equals(ownStudent.getId())) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.FORBIDDEN,
                        "You can only view your own analytics.");
            }

            records = attendanceRepository.findByStudentAndDeletedFalse(ownStudent);

        } else if (studentId != null) {

            if (!accessControlService.canAccessStudent(studentId)) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.FORBIDDEN,
                        "You cannot access this student.");
            }

            Student student = studentRepository.findByIdAndDeletedFalse(studentId)
                    .orElseThrow();

            records = attendanceRepository.findByStudentAndDeletedFalse(student);

        } else if (accessControlService.isAdmin()) {

            records = attendanceRepository.findAllByDeletedFalseAndStudent_DeletedFalseAndSubject_DeletedFalse();

        } else {

            records = attendanceRepository.findActiveByFacultyAssignedSubjects(accessControlService.getCurrentEmail());
        }

        records = records.stream()
                .filter(a -> a.getSubject() != null)
                .filter(a -> enrollmentRepository
                        .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                                a.getStudent().getId(),
                                a.getSubject().getId()))
                .filter(a -> accessibleSubjectIds.contains(
                        a.getSubject().getId()))
                .filter(a -> subjectId == null
                        || a.getSubject().getId().equals(subjectId))
                .filter(a -> startDate == null
                        || !a.getAttendanceDate().isBefore(startDate))
                .filter(a -> endDate == null
                        || !a.getAttendanceDate().isAfter(endDate))
                .collect(Collectors.toList());

        Map<String, List<Attendance>> bySubject = records.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getSubject().getId().toString()));

        List<AttendanceAnalyticsDTO> subjectBreakdown =
                new ArrayList<>();

        for (Subject subject : accessibleSubjects) {
            if (subjectId != null
                    && !subject.getId().equals(subjectId)) {
                continue;
            }

            List<Attendance> subjectRecords =
                    bySubject.getOrDefault(
                            subject.getId().toString(),
                            List.of());

            if (subjectRecords.isEmpty()) {
                continue;
            }

            subjectBreakdown.add(buildAnalytics(
                    null, null, null,
                    subject.getId(),
                    subject.getSubjectName(),
                    subjectRecords));
        }

        Map<Long, List<Attendance>> byStudent = records.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getStudent().getId()));

        List<AttendanceAnalyticsDTO> studentBreakdown =
                new ArrayList<>();

        for (Map.Entry<Long, List<Attendance>> entry
                : byStudent.entrySet()) {

            Student student = entry.getValue().get(0).getStudent();

            Map<Long, List<Attendance>> studentSubjects =
                    entry.getValue().stream()
                            .collect(Collectors.groupingBy(
                                    a -> a.getSubject().getId()));

            for (Map.Entry<Long, List<Attendance>> subjectEntry
                    : studentSubjects.entrySet()) {

                Subject subject =
                        subjectEntry.getValue().get(0).getSubject();

                studentBreakdown.add(buildAnalytics(
                        student.getId(),
                        student.getName(),
                        student.getRollNo(),
                        subject.getId(),
                        subject.getSubjectName(),
                        subjectEntry.getValue()));
            }
        }

        List<AttendanceTrendDTO> trends = records.stream()
                .collect(Collectors.groupingBy(
                        Attendance::getAttendanceDate,
                        TreeMap::new,
                        Collectors.toList()))
                .entrySet()
                .stream()
                .map(entry -> {
                    List<Attendance> daily = entry.getValue();

                    long present = countStatus(
                            daily, AttendanceStatus.PRESENT);

                    return new AttendanceTrendDTO(
                            entry.getKey(),
                            daily.size(),
                            present,
                            percentage(present, daily.size()));
                })
                .collect(Collectors.toList());

        long totalStudents = byStudent.size();
        long totalClasses = records.size();
        long present = countStatus(records, AttendanceStatus.PRESENT);
        long absent = countStatus(records, AttendanceStatus.ABSENT);

        long lowAttendanceCount = byStudent.values().stream()
                .filter(list -> {
                    long studentPresent = countStatus(
                            list, AttendanceStatus.PRESENT);

                    return percentage(studentPresent, list.size())
                            < SAFE_THRESHOLD;
                })
                .count();

        AnalyticsSummaryDTO summary = new AnalyticsSummaryDTO(
                totalStudents,
                totalClasses,
                present,
                absent,
                percentage(present, totalClasses),
                lowAttendanceCount);

        return new AnalyticsResponseDTO(
                summary,
                subjectBreakdown,
                studentBreakdown,
                trends);
    }

    private AttendanceAnalyticsDTO buildAnalytics(
            Long studentId,
            String studentName,
            String rollNo,
            Long subjectId,
            String subjectName,
            List<Attendance> records) {

        long total = records.size();
        long present = countStatus(records, AttendanceStatus.PRESENT);
        long absent = countStatus(records, AttendanceStatus.ABSENT);

        double attendancePercentage = percentage(present, total);

        return new AttendanceAnalyticsDTO(
                studentId,
                studentName,
                rollNo,
                subjectId,
                subjectName,
                total,
                present,
                absent,
                attendancePercentage,
                attendancePercentage < SAFE_THRESHOLD);
    }

    private long countStatus(
            List<Attendance> records,
            AttendanceStatus status) {

        return records.stream()
                .filter(a -> a.getStatus() == status)
                .count();
    }

    private double percentage(long present, long total) {
        return total == 0
                ? 0.0
                : Math.round((present * 10000.0) / total) / 100.0;
    }
}
