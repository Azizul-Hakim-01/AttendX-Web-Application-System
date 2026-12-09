
package com.attendance.repository;

import com.attendance.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findBySubjectNameContainingIgnoreCaseAndDeletedFalse(
            String subjectName);

    List<Subject> findDistinctByFaculty_IdAndDeletedFalse(Long facultyId);

    Optional<Subject> findByIdAndDeletedFalse(Long id);

    Optional<Subject> findByIdAndDeletedTrue(Long id);

    List<Subject> findAllByDeletedFalse();

    List<Subject> findAllByDeletedTrue();

    long countByDeletedFalse();

    // Includes deleted subjects when explicitly needed.
    List<Subject> findBySubjectNameContainingIgnoreCase(String subjectName);

    List<Subject> findDistinctByFaculty_Id(Long facultyId);

    long count();
}
