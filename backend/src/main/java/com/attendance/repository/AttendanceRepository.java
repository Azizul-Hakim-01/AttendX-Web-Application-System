
package com.attendance.repository;

import com.attendance.entity.Attendance;
import com.attendance.entity.Student;
import com.attendance.entity.Subject;
import com.attendance.enums.AttendanceStatus;
import com.attendance.entity.Enrollment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    // Active attendance records.
    List<Attendance> findAllByDeletedFalse();

    List<Attendance> findAllByDeletedFalseAndStudent_DeletedFalseAndSubject_DeletedFalse();
    @Query("""
    SELECT COUNT(a) FROM Attendance a
    WHERE a.deleted = false
    AND a.student.deleted = false
    AND a.subject.deleted = false
    AND EXISTS (
        SELECT e FROM Enrollment e
        WHERE e.student = a.student
        AND e.subject = a.subject
        AND e.deleted = false
    )
    """)
long countAllActiveAttendance();

    List<Attendance> findByStudentAndDeletedFalse(Student student);

    List<Attendance> findBySubjectAndDeletedFalse(Subject subject);

    List<Attendance> findByAttendanceDateAndDeletedFalse(LocalDate attendanceDate);

    List<Attendance> findByStudentAndSubjectAndDeletedFalse(
            Student student, Subject subject);

    List<Attendance> findBySubjectAndAttendanceDateAndDeletedFalse(
            Subject subject, LocalDate attendanceDate);

    boolean existsByStudentAndSubjectAndAttendanceDateAndDeletedFalse(
            Student student, Subject subject, LocalDate attendanceDate);

    long countByStudentAndDeletedFalse(Student student);

    long countByStudentAndStatusAndDeletedFalse(
            Student student, AttendanceStatus status);

    long countByStudentAndSubjectAndDeletedFalse(
            Student student, Subject subject);

    long countByStudentAndSubjectAndStatusAndDeletedFalse(
            Student student, Subject subject, AttendanceStatus status);

    // Recently Deleted attendance records.
    List<Attendance> findAllByDeletedTrue();

    java.util.Optional<Attendance> findByIdAndDeletedTrue(Long id);

    // Active attendance for a student's records under a faculty member.
    @Query("""
        SELECT a FROM Attendance a
        WHERE a.student.id = :studentId
        AND a.deleted = false
        AND a.student.deleted = false
        AND a.subject.deleted = false
        AND a.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE f.id = :facultyId
            AND f.deleted = false
            AND s.deleted = false
        )
        AND EXISTS (
            SELECT e.id FROM Enrollment e
            WHERE e.student.id = a.student.id
            AND e.subject.id = a.subject.id
            AND e.deleted = false
        )
        """)
    List<Attendance> findActiveByStudentAndFacultyAssignedSubjects(
            @Param("studentId") Long studentId,
            @Param("facultyId") Long facultyId
    );

    // All active attendance records for a faculty member's assigned subjects.
    @Query("""
        SELECT a FROM Attendance a
        WHERE a.deleted = false
        AND a.student.deleted = false
        AND a.subject.deleted = false
        AND a.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE LOWER(f.email) = LOWER(:facultyEmail)
            AND f.deleted = false
            AND s.deleted = false
        )
        AND EXISTS (
            SELECT e.id FROM Enrollment e
            WHERE e.student.id = a.student.id
            AND e.subject.id = a.subject.id
            AND e.deleted = false
        )
        """)
    List<Attendance> findActiveByFacultyAssignedSubjects(
            @Param("facultyEmail") String facultyEmail
    );

    // Faculty restoration scope: assignment only.
    // Does not require an active enrollment or active student.
    @Query("""
        SELECT a FROM Attendance a
        WHERE a.deleted = true
        AND a.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE f.id = :facultyId
            AND f.deleted = false
        )
        """)
    List<Attendance> findDeletedByFacultyAssignedSubjects(
            @Param("facultyId") Long facultyId
    );

    // Existing methods retained for compatibility and explicit
    // operations that need to include deleted records.
    List<Attendance> findByStudent(Student student);

    List<Attendance> findBySubject(Subject subject);

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    List<Attendance> findByStudentAndSubject(
            Student student, Subject subject);

    long countByStudent(Student student);

    long countByStudentAndStatus(
            Student student, AttendanceStatus status);

    long countByStudentAndSubject(Student student, Subject subject);

    long countByStudentAndSubjectAndStatus(
            Student student, Subject subject, AttendanceStatus status);

    List<Attendance> findBySubjectAndAttendanceDate(
            Subject subject, LocalDate attendanceDate);

    boolean existsByStudentAndSubjectAndAttendanceDate(
            Student student, Subject subject, LocalDate attendanceDate);

    @Query("""
        SELECT a FROM Attendance a
        WHERE a.student.id = :studentId
        AND a.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE f.id = :facultyId
        )
        """)
    List<Attendance> findByStudentAndFacultyAssignedSubjects(
            @Param("studentId") Long studentId,
            @Param("facultyId") Long facultyId
    );

    @Query("""
        SELECT a FROM Attendance a
        WHERE a.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE LOWER(f.email) = LOWER(:facultyEmail)
        )
        """)
    List<Attendance> findByFacultyAssignedSubjects(
            @Param("facultyEmail") String facultyEmail
    );
}
