

package com.attendance.repository;

import com.attendance.entity.AttendancePrediction;
import com.attendance.entity.Student;
import com.attendance.entity.Enrollment;
import com.attendance.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttendancePredictionRepository
        extends JpaRepository<AttendancePrediction, Long> {

    List<AttendancePrediction> findByStudent(Student student);

    List<AttendancePrediction> findByStudentAndSubjectIsNotNull(Student student);

    List<AttendancePrediction> findByStudentAndSubject(Student student, Subject subject);

@Query("""
    SELECT p FROM AttendancePrediction p
    WHERE p.student = :student
    AND p.subject IS NOT NULL
    AND p.student.deleted = false
    AND p.subject.deleted = false
    AND EXISTS (
        SELECT e FROM Enrollment e
        WHERE e.student = p.student
        AND e.subject = p.subject
        AND e.deleted = false
    )
    """)
List<AttendancePrediction> findActiveByStudent(
        @Param("student") Student student);

@Query("""
    SELECT p FROM AttendancePrediction p
    WHERE p.student = :student
    AND p.student.deleted = false
    AND (
        p.subject IS NULL
        OR (
            p.subject.deleted = false
            AND EXISTS (
                SELECT e FROM Enrollment e
                WHERE e.student = p.student
                AND e.subject = p.subject
                AND e.deleted = false
            )
        )
    )
    """)
List<AttendancePrediction> findActiveByStudentIncludingOverall(
        @Param("student") Student student);

    @Query("""
    SELECT p FROM AttendancePrediction p
    WHERE p.student.deleted = false
    AND (
        p.subject IS NULL
        OR (
            p.subject.deleted = false
            AND EXISTS (
                SELECT e FROM Enrollment e
                WHERE e.student = p.student
                AND e.subject = p.subject
                AND e.deleted = false
            )
        )
    )
    """)
    List<AttendancePrediction> findAllActivePredictions();

    void deleteByStudentAndSubjectIsNotNull(Student student);

    @Query("""
        SELECT p FROM AttendancePrediction p
        WHERE p.student.id = :studentId
        AND p.subject IS NOT NULL
        AND p.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE LOWER(f.email) = LOWER(:facultyEmail)
        )
        """)
    List<AttendancePrediction> findByStudentAndFacultyAssignedSubjects(
            @Param("studentId") Long studentId,
            @Param("facultyEmail") String facultyEmail);

    @Query("""
        SELECT p FROM AttendancePrediction p
        WHERE p.subject IS NOT NULL
        AND p.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE LOWER(f.email) = LOWER(:facultyEmail)
        )
        """)
    List<AttendancePrediction> findByFacultyAssignedSubjects(
            @Param("facultyEmail") String facultyEmail);

    @Query("""
        SELECT p FROM AttendancePrediction p
        WHERE p.subject IS NOT NULL
        AND p.student.deleted = false
        AND p.subject.deleted = false
        AND EXISTS (
            SELECT e FROM Enrollment e
            WHERE e.student = p.student
            AND e.subject = p.subject
            AND e.deleted = false
        )
        AND p.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE LOWER(f.email) = LOWER(:facultyEmail)
            AND f.deleted = false
            AND s.deleted = false
        )
        """)
    List<AttendancePrediction> findActiveByFacultyAssignedSubjects(
            @Param("facultyEmail") String facultyEmail);

    @Query("""
        SELECT p FROM AttendancePrediction p
        WHERE p.student.id = :studentId
        AND p.subject IS NOT NULL
        AND p.student.deleted = false
        AND p.subject.deleted = false
        AND EXISTS (
            SELECT e FROM Enrollment e
            WHERE e.student = p.student
            AND e.subject = p.subject
            AND e.deleted = false
        )
        AND p.subject.id IN (
            SELECT s.id FROM Subject s
            JOIN s.faculty f
            WHERE LOWER(f.email) = LOWER(:facultyEmail)
            AND f.deleted = false
            AND s.deleted = false
        )
        """)
    List<AttendancePrediction> findActiveByStudentAndFacultyAssignedSubjects(
            @Param("studentId") Long studentId,
            @Param("facultyEmail") String facultyEmail);
}

