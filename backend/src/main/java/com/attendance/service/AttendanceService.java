package com.attendance.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.attendance.entity.Faculty;
import com.attendance.repository.FacultyRepository;
import com.attendance.entity.Attendance;
import com.attendance.entity.Enrollment;
import com.attendance.entity.Student;
import com.attendance.entity.Subject;
import com.attendance.enums.AttendanceStatus;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.EnrollmentRepository;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final AccessControlService accessControlService;
    private final FacultyRepository facultyRepository;

public AttendanceService(
        AttendanceRepository attendanceRepository,
        EnrollmentRepository enrollmentRepository,
        FacultyRepository facultyRepository,
        StudentRepository studentRepository,
        SubjectRepository subjectRepository,
        AccessControlService accessControlService) {

    this.attendanceRepository = attendanceRepository;
    this.enrollmentRepository = enrollmentRepository;
    this.studentRepository = studentRepository;
    this.subjectRepository = subjectRepository;
    this.accessControlService = accessControlService;
    this.facultyRepository = facultyRepository;
}

public List<Attendance> getAllAttendance() {

    return attendanceRepository
            .findAllByDeletedFalseAndStudent_DeletedFalseAndSubject_DeletedFalse()
            .stream()
            .filter(attendance ->
                    enrollmentRepository.existsByStudent_IdAndSubject_IdAndDeletedFalse(
                            attendance.getStudent().getId(),
                            attendance.getSubject().getId()))
            .toList();
}

        public List<Attendance> getFacultyAssignedAttendance(
                String facultyEmail) {

        return attendanceRepository
                .findActiveByFacultyAssignedSubjects(facultyEmail);
        }

        public Attendance getAttendanceById(Long id) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Attendance not found with id: " + id));

        if (attendance.isDeleted()) {
                throw new ResourceNotFoundException(
                        "Attendance not found with id: " + id);
        }

        return attendance;
        }

        @Transactional
        public void deleteAttendance(Long id) {

        Attendance attendance = getAttendanceById(id);

        attendance.setDeleted(true);
        attendance.setDeletedAt(LocalDateTime.now());
        attendance.setDeletedBy(accessControlService.getCurrentEmail());

        attendanceRepository.save(attendance);
        }


    @Transactional
public Attendance markAttendance(
        Long studentId,
        Long subjectId,
        AttendanceStatus status) {

    Student student = studentRepository.findByIdAndDeletedFalse(studentId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Active student not found with id: " + studentId));

    Subject subject = subjectRepository.findByIdAndDeletedFalse(subjectId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Active subject not found with id: " + subjectId));

    boolean enrolled = enrollmentRepository
            .existsByStudent_IdAndSubject_IdAndDeletedFalse(
                    studentId, subjectId);

    if (!enrolled) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Student is not actively enrolled in this subject.");
    }

    LocalDate today = LocalDate.now();

    Attendance existingAttendance = attendanceRepository
            .findBySubjectAndAttendanceDate(subject, today)
            .stream()
            .filter(record -> record.getStudent().getId().equals(studentId))
            .findFirst()
            .orElse(null);

    if (existingAttendance != null) {

        if (!existingAttendance.isDeleted()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Attendance already marked for this student and subject today.");
        }

        // Restore the existing record instead of creating a duplicate.
        existingAttendance.setDeleted(false);
        existingAttendance.setDeletedAt(null);
        existingAttendance.setDeletedBy(null);
        existingAttendance.setStatus(status);

        return attendanceRepository.save(existingAttendance);
    }

    Attendance attendance = new Attendance();
    attendance.setStudent(student);
    attendance.setSubject(subject);
    attendance.setAttendanceDate(today);
    attendance.setStatus(status);

    return attendanceRepository.save(attendance);
}

@Transactional
public List<Attendance> saveBulkAttendance(
        Long subjectId,
        LocalDate attendanceDate,
        List<Long> presentStudentIds) {

    if (subjectId == null || attendanceDate == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Subject and attendance date are required.");
    }

    Subject subject = subjectRepository.findByIdAndDeletedFalse(subjectId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Active subject not found with id: " + subjectId));

    List<Enrollment> enrollments = enrollmentRepository
            .findBySubject_IdAndDeletedFalse(subjectId)
            .stream()
            .filter(enrollment -> !enrollment.getStudent().isDeleted())
            .toList();

    Set<Long> enrolledStudentIds = enrollments.stream()
            .map(enrollment -> enrollment.getStudent().getId())
            .collect(Collectors.toSet());

    Set<Long> presentIds = presentStudentIds == null
            ? new HashSet<>()
            : new HashSet<>(presentStudentIds);

    if (!enrolledStudentIds.containsAll(presentIds)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Attendance can only be saved for actively enrolled students.");
    }

    Map<Long, Attendance> existingRecords = new HashMap<>();

    attendanceRepository
            .findBySubjectAndAttendanceDate(subject, attendanceDate)
            .forEach(record ->
                    existingRecords.put(
                            record.getStudent().getId(), record));

    List<Attendance> recordsToSave = new ArrayList<>();

    for (Enrollment enrollment : enrollments) {

        Student student = enrollment.getStudent();
        Long studentId = student.getId();

        Attendance attendance = existingRecords.get(studentId);

        if (attendance == null) {
            attendance = new Attendance();
            attendance.setStudent(student);
            attendance.setSubject(subject);
            attendance.setAttendanceDate(attendanceDate);
        } else if (attendance.isDeleted()) {
            // Restore the existing record instead of creating a duplicate.
            attendance.setDeleted(false);
            attendance.setDeletedAt(null);
            attendance.setDeletedBy(null);
        }

        attendance.setStatus(
                presentIds.contains(studentId)
                        ? AttendanceStatus.PRESENT
                        : AttendanceStatus.ABSENT);

        recordsToSave.add(attendance);
    }

    return attendanceRepository.saveAll(recordsToSave);
}


public List<Attendance> getStudentAttendance(Long studentId) {

    Student student = studentRepository.findByIdAndDeletedFalse(studentId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Student not found with id: " + studentId));

    return attendanceRepository.findByStudentAndDeletedFalse(student)
            .stream()
            .filter(attendance -> !attendance.getSubject().isDeleted())
            .filter(attendance ->
                    enrollmentRepository.existsByStudent_IdAndSubject_IdAndDeletedFalse(
                            studentId,
                            attendance.getSubject().getId()))
            .toList();
}

public List<Attendance> getSubjectAttendance(Long subjectId) {

    Subject subject = subjectRepository.findByIdAndDeletedFalse(subjectId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Subject not found with id: " + subjectId));

    return attendanceRepository.findBySubjectAndDeletedFalse(subject)
            .stream()
            .filter(attendance -> !attendance.getStudent().isDeleted())
            .filter(attendance ->
                    enrollmentRepository.existsByStudent_IdAndSubject_IdAndDeletedFalse(
                            attendance.getStudent().getId(),
                            subjectId))
            .toList();
}

public List<Attendance> getSubjectAttendanceByDate(
        Long subjectId,
        LocalDate attendanceDate) {

    Subject subject = subjectRepository.findByIdAndDeletedFalse(subjectId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Subject not found with id: " + subjectId));

    return attendanceRepository
            .findBySubjectAndAttendanceDateAndDeletedFalse(
                    subject, attendanceDate)
            .stream()
            .filter(attendance -> !attendance.getStudent().isDeleted())
            .filter(attendance ->
                    enrollmentRepository.existsByStudent_IdAndSubject_IdAndDeletedFalse(
                            attendance.getStudent().getId(),
                            subjectId))
            .toList();
}

public List<Attendance> getAttendanceByDate(
        LocalDate attendanceDate) {

    return attendanceRepository
            .findByAttendanceDateAndDeletedFalse(attendanceDate)
            .stream()
            .filter(attendance -> !attendance.getStudent().isDeleted())
            .filter(attendance -> !attendance.getSubject().isDeleted())
            .filter(attendance ->
                    enrollmentRepository.existsByStudent_IdAndSubject_IdAndDeletedFalse(
                            attendance.getStudent().getId(),
                            attendance.getSubject().getId()))
            .toList();
}

public double calculateAttendancePercentage(Long studentId) {

    List<Attendance> records = getStudentAttendance(studentId);

    if (records.isEmpty()) {
        return 0.0;
    }

    long presentClasses = records.stream()
            .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
            .count();

    return ((double) presentClasses / records.size()) * 100;
}

    public boolean isLowAttendance(
            Long studentId) {

        return calculateAttendancePercentage(
                studentId) < 75.0;
    }

    // ===================================
    // NEW FEATURE
    // CLASSES NEEDED TO REACH 75%
    // ===================================

public int classesNeededForSafeAttendance(Long studentId) {

    List<Attendance> records = getStudentAttendance(studentId);

    long totalClasses = records.size();

    long presentClasses = records.stream()
            .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
            .count();

    double currentPercentage = totalClasses == 0
            ? 0
            : ((double) presentClasses / totalClasses) * 100;

    if (currentPercentage >= 75.0) {
        return 0;
    }

    int x = 0;

    while (((double) (presentClasses + x) / (totalClasses + x)) * 100 < 75.0) {
        x++;
    }

    return x;
}


    public double calculateAttendancePercentageFromRecords(
            List<Attendance> records) {

        if (records.isEmpty()) {
            return 0.0;
        }

        long presentClasses = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        return ((double) presentClasses / records.size()) * 100;
    }

    public boolean isLowAttendanceFromRecords(
            List<Attendance> records) {

        return calculateAttendancePercentageFromRecords(records) < 75.0;
    }

    public int classesNeededForSafeAttendanceFromRecords(
            List<Attendance> records) {

        long totalClasses = records.size();

        long presentClasses = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        double currentPercentage = totalClasses == 0
                ? 0.0
                : ((double) presentClasses / totalClasses) * 100;

        if (currentPercentage >= 75.0) {
            return 0;
        }

        int x = 0;

        while (((double) (presentClasses + x)
                / (totalClasses + x)) * 100 < 75.0) {
            x++;
        }

        return x;
    }



 public List<Attendance> getRecentlyDeletedAttendance() {

    if (accessControlService.isAdmin()) {
        return attendanceRepository.findAllByDeletedTrue();
    }

    if (accessControlService.isFaculty()) {

        Faculty faculty = facultyRepository
                .findByEmailAndDeletedFalse(
                        accessControlService.getCurrentEmail())
                .orElseThrow(() -> new AccessDeniedException(
                        "Active faculty profile not found."));

        return attendanceRepository
                .findDeletedByFacultyAssignedSubjects(faculty.getId());
    }

    throw new AccessDeniedException(
            "You are not authorized to view deleted attendance.");
}

@Transactional
public Attendance restoreAttendance(Long id) {

    if (!accessControlService.canRestoreAttendance(id)) {
        throw new AccessDeniedException(
                "You are not authorized to restore this attendance.");
    }

    Attendance attendance = attendanceRepository
            .findByIdAndDeletedTrue(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Deleted attendance not found with id: " + id));

    attendance.setDeleted(false);
    attendance.setDeletedAt(null);
    attendance.setDeletedBy(null);

    return attendanceRepository.save(attendance);
}


}