
package com.attendance.repository;

import com.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Active accounts.
    Optional<User> findByEmailAndActiveTrue(String email);

    Optional<User> findByIdAndActiveTrue(Long id);

    boolean existsByEmailAndActiveTrue(String email);

    // Includes inactive accounts when needed for restoration or administration.
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
