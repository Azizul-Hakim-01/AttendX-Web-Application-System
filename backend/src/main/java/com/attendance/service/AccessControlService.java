package com.attendance.service;

import com.attendance.entity.Attendance;
import com.attendance.entity.Enrollment;
import com.attendance.entity.Faculty;
import com.attendance.entity.Student;
import com.attendance.entity.Subject;
import com.attendance.entity.User;
import com.attendance.enums.Role;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.EnrollmentRepository;
import com.attendance.repository.FacultyRepository;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.SubjectRepository;
import com.attendance.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AccessControlService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final SubjectRepository subjectRepository;
    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AccessControlService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            SubjectRepository subjectRepository,
            AttendanceRepository attendanceRepository,
            EnrollmentRepository enrollmentRepository) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.subjectRepository = subjectRepository;
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public String getCurrentEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getName() == null) {
            return null;
        }

        return authentication.getName();
    }

private User getCurrentUser() {

    String email = getCurrentEmail();

    if (email == null) {
        return null;
    }

    return userRepository.findByEmailAndActiveTrue(email).orElse(null);
}

    public boolean isAdmin() {
        User user = getCurrentUser();
        return user != null && user.getRole() == Role.ADMIN;
    }

    public boolean isFaculty() {
        User user = getCurrentUser();
        return user != null && user.getRole() == Role.FACULTY;
    }

    public boolean isStudent() {
        User user = getCurrentUser();
        return user != null && user.getRole() == Role.STUDENT;
    }

public boolean canAccessStudent(Long studentId) {

    User user = getCurrentUser();

    if (user == null || studentId == null) {
        return false;
    }

    Student student = studentRepository
            .findByIdAndDeletedFalse(studentId)
            .orElse(null);

    if (student == null) {
        return false;
    }

    if (user.getRole() == Role.ADMIN) {
        return true;
    }

    if (user.getRole() == Role.STUDENT) {
        return user.getEmail().equalsIgnoreCase(student.getEmail());
    }

    if (user.getRole() == Role.FACULTY) {

        Faculty faculty = facultyRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (faculty == null) {
            return false;
        }

        Set<Long> assignedSubjectIds =
                subjectRepository
                        .findDistinctByFaculty_IdAndDeletedFalse(faculty.getId())
                        .stream()
                        .map(Subject::getId)
                        .collect(Collectors.toSet());

        return enrollmentRepository
                .findByStudent_IdAndDeletedFalse(studentId)
                .stream()
                .anyMatch(enrollment ->
                        !enrollment.getSubject().isDeleted()
                        && assignedSubjectIds.contains(
                                enrollment.getSubject().getId()));
    }

    return false;
}

public boolean canAccessSubject(Long subjectId) {

    User user = getCurrentUser();

    if (user == null || subjectId == null) {
        return false;
    }

    Subject subject = subjectRepository
            .findByIdAndDeletedFalse(subjectId)
            .orElse(null);

    if (subject == null) {
        return false;
    }

    if (user.getRole() == Role.ADMIN) {
        return true;
    }

    if (user.getRole() == Role.STUDENT) {

        Student student = studentRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (student == null) {
            return false;
        }

        return enrollmentRepository
                .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                        student.getId(), subjectId);
    }

    if (user.getRole() == Role.FACULTY) {

        Faculty faculty = facultyRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (faculty == null) {
            return false;
        }

        return subjectRepository
                .findDistinctByFaculty_IdAndDeletedFalse(faculty.getId())
                .stream()
                .anyMatch(s -> s.getId().equals(subjectId));
    }

    return false;
}

public List<Subject> getAccessibleSubjects() {

    User user = getCurrentUser();

    if (user == null) {
        return List.of();
    }

    if (user.getRole() == Role.ADMIN) {
        return subjectRepository.findAllByDeletedFalse();
    }

    if (user.getRole() == Role.STUDENT) {

        Student student = studentRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (student == null) {
            return List.of();
        }

        return enrollmentRepository
                .findByStudent_IdAndDeletedFalse(student.getId())
                .stream()
                .map(Enrollment::getSubject)
                .filter(subject -> !subject.isDeleted())
                .distinct()
                .collect(Collectors.toList());
    }

    if (user.getRole() == Role.FACULTY) {

        Faculty faculty = facultyRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (faculty == null) {
            return List.of();
        }

        return subjectRepository
                .findDistinctByFaculty_IdAndDeletedFalse(faculty.getId());
    }

    return List.of();
}

public boolean canAccessStudentInSubject(
        Long studentId, Long subjectId) {

    User user = getCurrentUser();

    if (user == null || studentId == null || subjectId == null) {
        return false;
    }

    Student student = studentRepository
            .findByIdAndDeletedFalse(studentId)
            .orElse(null);

    Subject subject = subjectRepository
            .findByIdAndDeletedFalse(subjectId)
            .orElse(null);

    if (student == null || subject == null) {
        return false;
    }

    if (user.getRole() == Role.ADMIN) {
        return enrollmentRepository
                .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                        studentId, subjectId);
    }

    if (user.getRole() == Role.STUDENT) {
        return user.getEmail()
                .equalsIgnoreCase(student.getEmail())
                && enrollmentRepository
                .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                        studentId, subjectId);
    }

    if (user.getRole() == Role.FACULTY) {

        Faculty faculty = facultyRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (faculty == null) {
            return false;
        }

        boolean assignedSubject =
                subjectRepository
                        .findDistinctByFaculty_IdAndDeletedFalse(faculty.getId())
                        .stream()
                        .anyMatch(s -> s.getId().equals(subjectId));

        if (!assignedSubject) {
            return false;
        }

        return enrollmentRepository
                .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                        studentId, subjectId);
    }

    return false;
}

public boolean canAccessAttendance(Long attendanceId) {

    User user = getCurrentUser();

    if (user == null || attendanceId == null) {
        return false;
    }

    // Students have read-only access to attendance.
    if (user.getRole() == Role.STUDENT) {
        return false;
    }

    Attendance attendance = attendanceRepository
            .findById(attendanceId)
            .orElse(null);

    if (attendance == null || attendance.isDeleted()) {
        return false;
    }

    if (user.getRole() == Role.ADMIN) {
        return !attendance.getStudent().isDeleted()
                && !attendance.getSubject().isDeleted()
                && enrollmentRepository
                .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                        attendance.getStudent().getId(),
                        attendance.getSubject().getId());
    }

    if (user.getRole() == Role.FACULTY) {
        return canAccessStudentInSubject(
                attendance.getStudent().getId(),
                attendance.getSubject().getId());
    }

    return false;
}

public List<Attendance> getAccessibleStudentAttendance(
        Long studentId) {

    User user = getCurrentUser();

    if (user == null || studentId == null) {
        return List.of();
    }

    Student student = studentRepository
            .findByIdAndDeletedFalse(studentId)
            .orElse(null);

    if (student == null) {
        return List.of();
    }

    if (user.getRole() == Role.ADMIN) {

        return attendanceRepository
                .findByStudentAndDeletedFalse(student)
                .stream()
                .filter(attendance ->
                        !attendance.getSubject().isDeleted())
                .filter(attendance ->
                        enrollmentRepository
                                .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                                        studentId,
                                        attendance.getSubject().getId()))
                .toList();
    }

    if (user.getRole() == Role.STUDENT) {

        if (!user.getEmail().equalsIgnoreCase(student.getEmail())) {
            return List.of();
        }

        return attendanceRepository
                .findByStudentAndDeletedFalse(student)
                .stream()
                .filter(attendance ->
                        !attendance.getSubject().isDeleted())
                .filter(attendance ->
                        enrollmentRepository
                                .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                                        studentId,
                                        attendance.getSubject().getId()))
                .toList();
    }

    if (user.getRole() == Role.FACULTY) {

        Faculty faculty = facultyRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (faculty == null) {
            return List.of();
        }

        return attendanceRepository
                .findActiveByStudentAndFacultyAssignedSubjects(
                        studentId,
                        faculty.getId());
    }

    return List.of();
}

    public boolean canRestoreAttendance(Long attendanceId) {

    User user = getCurrentUser();

    if (user == null || attendanceId == null) {
        return false;
    }

    Attendance attendance = attendanceRepository
            .findByIdAndDeletedTrue(attendanceId)
            .orElse(null);

    if (attendance == null) {
        return false;
    }

    if (user.getRole() == Role.ADMIN) {
        return true;
    }

    if (user.getRole() == Role.FACULTY) {

        Faculty faculty = facultyRepository
                .findByEmailAndDeletedFalse(user.getEmail())
                .orElse(null);

        if (faculty == null) {
            return false;
        }

        return attendanceRepository
                .findDeletedByFacultyAssignedSubjects(faculty.getId())
                .stream()
                .anyMatch(record ->
                        record.getId().equals(attendanceId));
    }

    return false;
}

}