
package com.attendance.repository;

import com.attendance.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    Optional<Faculty> findByEmailAndDeletedFalse(String email);

    Optional<Faculty> findByIdAndDeletedFalse(Long id);

    Optional<Faculty> findByIdAndDeletedTrue(Long id);

    List<Faculty> findAllByDeletedFalse();

    List<Faculty> findAllByDeletedTrue();

    boolean existsByEmailAndDeletedFalse(String email);

    List<Faculty> findByDepartmentAndDeletedFalse(String department);

    long countByDeletedFalse();

    // Includes deleted records when explicitly needed.
    Optional<Faculty> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Faculty> findByDepartment(String department);

    long count();
}
