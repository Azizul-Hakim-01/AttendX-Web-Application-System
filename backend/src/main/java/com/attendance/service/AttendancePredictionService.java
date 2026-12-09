
package com.attendance.service;

import com.attendance.entity.AttendancePrediction;
import com.attendance.entity.Enrollment;
import com.attendance.entity.Student;
import com.attendance.entity.Subject;
import com.attendance.enums.AttendanceStatus;
import com.attendance.enums.RiskLevel;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.AttendancePredictionRepository;
import com.attendance.repository.EnrollmentRepository;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.StudentRepository;
import com.attendance.service.AccessControlService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AttendancePredictionService {

    private final AttendancePredictionRepository attendancePredictionRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AccessControlService accessControlService;

public AttendancePredictionService(
        AttendancePredictionRepository attendancePredictionRepository,
        StudentRepository studentRepository,
        AttendanceRepository attendanceRepository,
        EnrollmentRepository enrollmentRepository,
        AccessControlService accessControlService) {

    this.attendancePredictionRepository = attendancePredictionRepository;
    this.studentRepository = studentRepository;
    this.attendanceRepository = attendanceRepository;
    this.enrollmentRepository = enrollmentRepository;
    this.accessControlService = accessControlService;
}

    // GET PREDICTIONS ACCORDING TO THE LOGGED-IN USER'S ROLE
    public List<AttendancePrediction> getAllPredictions() {

        if (accessControlService.isAdmin()) {
            return attendancePredictionRepository
        .findAllActivePredictions();
        }

        if (accessControlService.isFaculty()) {
            return attendancePredictionRepository
                    .findActiveByFacultyAssignedSubjects(
                            accessControlService.getCurrentEmail());
        }

        if (accessControlService.isStudent()) {
            Student student = studentRepository
                    .findByEmailAndDeletedFalse(accessControlService.getCurrentEmail())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Student profile not found for current account"));

            return attendancePredictionRepository
                    .findActiveByStudent(student);
        }

        throw new org.springframework.security.access.AccessDeniedException(
                "You are not authorized to view predictions");
    }

    // SAVE PREDICTION
    public AttendancePrediction savePrediction(
            AttendancePrediction prediction) {

        return attendancePredictionRepository.save(prediction);
    }

    // GET PREDICTIONS OF SINGLE STUDENT
public List<AttendancePrediction> getPredictionsByStudent(
        Long studentId) {

    Student student = studentRepository.findByIdAndDeletedFalse(studentId)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Student not found with id: " + studentId));

    if (accessControlService.isFaculty()) {
        return attendancePredictionRepository
                .findActiveByStudentAndFacultyAssignedSubjects(
                        studentId,
                        accessControlService.getCurrentEmail());
    }

    return attendancePredictionRepository.findActiveByStudentIncludingOverall(student);
}

    // DELETE PREDICTION
    public void deletePrediction(Long id) {
        attendancePredictionRepository.deleteById(id);
    }

    // GENERATE SUBJECT-WISE ATTENDANCE RISK FOR ONE STUDENT
    @Transactional
    public List<AttendancePrediction> generatePrediction(Long studentId) {

        Student student = studentRepository.findByIdAndDeletedFalse(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with id: " + studentId));

        // Delete only old subject-wise predictions.
        // Existing overall predictions are preserved.
        attendancePredictionRepository
                .deleteByStudentAndSubjectIsNotNull(student);

        // Generate predictions only for subjects the student is enrolled in.
        List<Enrollment> enrollments =
                enrollmentRepository.findByStudent_IdAndDeletedFalse(studentId)
                .stream()
                .filter(enrollment -> !enrollment.getSubject().isDeleted())
                .toList();

        List<AttendancePrediction> generatedPredictions =
                new ArrayList<>();

        for (Enrollment enrollment : enrollments) {

            Subject subject = enrollment.getSubject();

            long presentClasses =
                attendanceRepository.countByStudentAndSubjectAndStatusAndDeletedFalse(
                    student, subject, AttendanceStatus.PRESENT);

            long absentClasses =
            attendanceRepository.countByStudentAndSubjectAndStatusAndDeletedFalse(
                student, subject, AttendanceStatus.ABSENT);

            // Ignore legacy LATE records.
            long totalClasses = presentClasses + absentClasses;

            // Skip subjects without valid attendance records.
            if (totalClasses == 0) {
                continue;
            }

            double percentage =
                    (presentClasses * 100.0) / totalClasses;

            int requiredPresentClasses = (int) Math.max(
                    0,
                    Math.ceil(3.0 * totalClasses - 4.0 * presentClasses)
            );

            RiskLevel riskLevel;

            if (percentage >= 75) {
                riskLevel = RiskLevel.LOW;
            } else if (percentage >= 60) {
                riskLevel = RiskLevel.MEDIUM;
            } else {
                riskLevel = RiskLevel.HIGH;
            }

            AttendancePrediction prediction =
                    new AttendancePrediction();

            prediction.setStudent(student);
            prediction.setSubject(subject);
            prediction.setPredictedPercentage(percentage);
            prediction.setRequiredPresentClasses(requiredPresentClasses);
            prediction.setRiskLevel(riskLevel);
            prediction.setPredictionDate(LocalDateTime.now());

            generatedPredictions.add(
                    attendancePredictionRepository.save(prediction));
        }

        return generatedPredictions;
    }
    // GENERATE SUBJECT-WISE PREDICTIONS FOR ALL STUDENTS
    @Transactional
    public void generateAllPredictions() {

        List<Student> students = studentRepository.findAllByDeletedFalse();

        for (Student student : students) {
            generatePrediction(student.getId());
        }
    }
}

