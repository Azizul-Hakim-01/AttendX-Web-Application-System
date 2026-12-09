
package com.attendance.repository;

import com.attendance.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByRollNoAndDeletedFalse(String rollNo);

    Optional<Student> findByEmailAndDeletedFalse(String email);

    Optional<Student> findByIdAndDeletedFalse(Long id);

    Optional<Student> findByIdAndDeletedTrue(Long id);

    List<Student> findAllByDeletedFalse();

    List<Student> findAllByDeletedTrue();

    boolean existsByRollNoAndDeletedFalse(String rollNo);

    boolean existsByEmailAndDeletedFalse(String email);

    List<Student> findByDepartmentAndDeletedFalse(String department);

    long countByDeletedFalse();

    // Includes deleted records when explicitly needed.
    Optional<Student> findByRollNo(String rollNo);

    Optional<Student> findByEmail(String email);

    boolean existsByRollNo(String rollNo);

    boolean existsByEmail(String email);

    List<Student> findByDepartment(String department);

    long count();
}
