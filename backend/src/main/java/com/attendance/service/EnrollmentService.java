package com.attendance.service;

import com.attendance.dto.EnrollmentResponse;
import com.attendance.entity.Enrollment;
import com.attendance.entity.Student;
import com.attendance.entity.Subject;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.EnrollmentRepository;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.SubjectRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final AccessControlService accessControlService;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            AccessControlService accessControlService) {

        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.accessControlService = accessControlService;
    }

        public EnrollmentResponse enrollStudent(Long studentId, Long subjectId) {

        Student student = studentRepository.findByIdAndDeletedFalse(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active student not found with id: " + studentId));

        Subject subject = subjectRepository.findByIdAndDeletedFalse(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active subject not found with id: " + subjectId));

        Enrollment activeEnrollment = enrollmentRepository
                .findByStudent_IdAndSubject_IdAndDeletedFalse(studentId, subjectId)
                .orElse(null);

        if (activeEnrollment != null) {
                throw new IllegalArgumentException(
                        "This student is already enrolled in this subject.");
        }

        Enrollment deletedEnrollment = enrollmentRepository
                .findByStudent_IdAndSubject_IdAndDeletedTrue(studentId, subjectId)
                .orElse(null);

        if (deletedEnrollment != null) {
                deletedEnrollment.setDeleted(false);
                deletedEnrollment.setDeletedAt(null);
                deletedEnrollment.setDeletedBy(null);

                return toResponse(enrollmentRepository.save(deletedEnrollment));
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setSubject(subject);

        return toResponse(enrollmentRepository.save(enrollment));
        }

        @Transactional(readOnly = true)
        public List<EnrollmentResponse> getEnrollmentsBySubject(Long subjectId) {

        subjectRepository.findByIdAndDeletedFalse(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active subject not found with id: " + subjectId));

        return enrollmentRepository.findBySubject_IdAndDeletedFalse(subjectId)
                .stream()
                .filter(enrollment ->
                        !enrollment.getStudent().isDeleted())
                .map(this::toResponse)
                .toList();
        }

        @Transactional(readOnly = true)
        public List<EnrollmentResponse> getEnrollmentsByStudent(Long studentId) {

        studentRepository.findByIdAndDeletedFalse(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active student not found with id: " + studentId));

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudent_IdAndDeletedFalse(studentId)
                        .stream()
                        .filter(enrollment ->
                                !enrollment.getSubject().isDeleted())
                        .toList();

        if (accessControlService.isFaculty()) {
                Set<Long> accessibleSubjectIds =
                        accessControlService.getAccessibleSubjects()
                                .stream()
                                .map(Subject::getId)
                                .collect(Collectors.toSet());

                return enrollments.stream()
                        .filter(enrollment ->
                                accessibleSubjectIds.contains(
                                        enrollment.getSubject().getId()))
                        .map(this::toResponse)
                        .toList();
        }

        return enrollments.stream()
                .map(this::toResponse)
                .toList();
        }

        public void removeEnrollment(Long studentId, Long subjectId) {

        Enrollment enrollment = enrollmentRepository
                .findByStudent_IdAndSubject_IdAndDeletedFalse(studentId, subjectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active enrollment not found for this student and subject."));

        enrollment.setDeleted(true);
        enrollment.setDeletedAt(LocalDateTime.now());
        enrollment.setDeletedBy(accessControlService.getCurrentEmail());

        enrollmentRepository.save(enrollment);
        }

        @Transactional(readOnly = true)
        public List<EnrollmentResponse> getRecentlyDeletedEnrollments() {

        return enrollmentRepository.findAllByDeletedTrue()
                .stream()
                .map(this::toResponse)
                .toList();
        }

        public EnrollmentResponse restoreEnrollment(Long id) {

        Enrollment enrollment = enrollmentRepository.findByIdAndDeletedTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Deleted enrollment not found with id: " + id));

        if (enrollment.getStudent().isDeleted()) {
                throw new IllegalArgumentException(
                        "Restore the student before restoring this enrollment.");
        }

        if (enrollment.getSubject().isDeleted()) {
                throw new IllegalArgumentException(
                        "Restore the subject before restoring this enrollment.");
        }

        enrollment.setDeleted(false);
        enrollment.setDeletedAt(null);
        enrollment.setDeletedBy(null);

        return toResponse(enrollmentRepository.save(enrollment));
        }

    private EnrollmentResponse toResponse(Enrollment enrollment) {

        Student student = enrollment.getStudent();
        Subject subject = enrollment.getSubject();

        return new EnrollmentResponse(
                enrollment.getId(),
                student.getId(),
                student.getRollNo(),
                student.getName(),
                student.getEmail(),
                subject.getId(),
                subject.getSubjectName()
        );
    }
}
