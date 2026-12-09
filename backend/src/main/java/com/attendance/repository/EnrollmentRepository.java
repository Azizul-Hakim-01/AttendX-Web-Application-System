
package com.attendance.repository;

import com.attendance.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // Active enrollment checks and queries.
    boolean existsByStudent_IdAndSubject_IdAndDeletedFalse(
            Long studentId, Long subjectId);

    Optional<Enrollment> findByStudent_IdAndSubject_IdAndDeletedFalse(
            Long studentId, Long subjectId);

    List<Enrollment> findByStudent_IdAndDeletedFalse(Long studentId);

    List<Enrollment> findBySubject_IdAndDeletedFalse(Long subjectId);

    List<Enrollment> findAllByDeletedFalse();

    // Deleted enrollment queries for Recently Deleted and restoration.
    Optional<Enrollment> findByStudent_IdAndSubject_IdAndDeletedTrue(
            Long studentId, Long subjectId);

    List<Enrollment> findAllByDeletedTrue();

    Optional<Enrollment> findByIdAndDeletedTrue(Long id);

    // Includes deleted records when explicitly needed.
    boolean existsByStudent_IdAndSubject_Id(Long studentId, Long subjectId);

    List<Enrollment> findByStudent_Id(Long studentId);

    List<Enrollment> findBySubject_Id(Long subjectId);

    void deleteByStudent_IdAndSubject_Id(Long studentId, Long subjectId);
}
