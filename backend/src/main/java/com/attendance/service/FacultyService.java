


package com.attendance.service;

import com.attendance.dto.FacultyRequest;
import com.attendance.entity.Faculty;
import com.attendance.entity.Student;
import com.attendance.entity.User;
import com.attendance.enums.Role;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.FacultyRepository;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.time.LocalDateTime;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessControlService accessControlService;

        public FacultyService(
                FacultyRepository facultyRepository,
                StudentRepository studentRepository,
                UserRepository userRepository,
                PasswordEncoder passwordEncoder,
                AccessControlService accessControlService) {

        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessControlService = accessControlService;
        }

        public List<Faculty> getAllFaculty() {
        return facultyRepository.findAllByDeletedFalse();
        }

        public List<Faculty> getRecentlyDeletedFaculty() {
        return facultyRepository.findAllByDeletedTrue();
        }

        public Faculty getFacultyById(Long id) {
        return facultyRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Faculty not found with id: " + id));
        }

    @Transactional
    public Faculty saveFaculty(FacultyRequest request) {

        String email = normalizeEmail(request.getEmail());

        validateProfile(request, null, email);

        if (request.getPassword() == null ||
                request.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required when creating a faculty account.");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account already exists with this email.");
        }

        Faculty faculty = new Faculty();
        faculty.setName(request.getName().trim());
        faculty.setEmail(email);
        faculty.setDepartment(request.getDepartment().trim());

        Faculty savedFaculty = facultyRepository.save(faculty);

        User user = new User();
        user.setName(savedFaculty.getName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.FACULTY);

        userRepository.save(user);

        return savedFaculty;
    }

    @Transactional
    public Faculty updateFaculty(Long id, FacultyRequest request) {

        Faculty faculty = getFacultyById(id);

        String oldEmail = normalizeEmail(faculty.getEmail());
        String newEmail = normalizeEmail(request.getEmail());

        validateProfile(request, id, newEmail);

        User linkedUser = oldEmail == null ? null :
                userRepository.findByEmail(oldEmail).orElse(null);

        if (linkedUser != null && linkedUser.getRole() != Role.FACULTY) {
            throw new IllegalArgumentException(
                    "The existing email is not linked to a faculty account.");
        }

        User emailOwner = userRepository.findByEmail(newEmail).orElse(null);

        if (emailOwner != null &&
                (linkedUser == null ||
                        !emailOwner.getId().equals(linkedUser.getId()))) {
            throw new IllegalArgumentException(
                    "This email is already used by another account.");
        }

        if (linkedUser == null &&
                (request.getPassword() == null ||
                        request.getPassword().isBlank())) {
            throw new IllegalArgumentException(
                    "Enter a password to create this faculty login account.");
        }

        faculty.setName(request.getName().trim());
        faculty.setEmail(newEmail);
        faculty.setDepartment(request.getDepartment().trim());

        if (linkedUser == null) {
            linkedUser = new User();
            linkedUser.setRole(Role.FACULTY);
            linkedUser.setPassword(
                    passwordEncoder.encode(request.getPassword()));
        } else if (request.getPassword() != null &&
                !request.getPassword().isBlank()) {
            linkedUser.setPassword(
                    passwordEncoder.encode(request.getPassword()));
        }

        linkedUser.setName(faculty.getName());
        linkedUser.setEmail(newEmail);

        userRepository.save(linkedUser);

        return facultyRepository.save(faculty);
    }

    private void validateProfile(
            FacultyRequest request, Long currentId, String email) {

        if (request.getName() == null ||
                request.getName().isBlank() ||
                email == null ||
                email.isBlank() ||
                request.getDepartment() == null ||
                request.getDepartment().isBlank()) {
            throw new IllegalArgumentException(
                    "Name, email and department are required.");
        }

        Faculty existingFaculty = facultyRepository.findByEmail(email)
                .orElse(null);

        if (existingFaculty != null &&
                !existingFaculty.getId().equals(currentId)) {
            throw new IllegalArgumentException(
                    "This email is already used by another faculty member.");
        }

        if (studentRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "This email is already used by a student.");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? null :
                email.trim().toLowerCase(Locale.ROOT);
    }

        @Transactional
        public void deleteFaculty(Long id) {
        Faculty faculty = getFacultyById(id);

        faculty.setDeleted(true);
        faculty.setDeletedAt(LocalDateTime.now());
        faculty.setDeletedBy(accessControlService.getCurrentEmail());

        userRepository.findByEmail(normalizeEmail(faculty.getEmail()))
                .filter(user -> user.getRole() == Role.FACULTY)
                .ifPresent(user -> {
                        user.setActive(false);
                        userRepository.save(user);
                });

        facultyRepository.save(faculty);
        }

        @Transactional
        public Faculty restoreFaculty(Long id) {
        Faculty faculty = facultyRepository.findByIdAndDeletedTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Deleted faculty not found with id: " + id));

        faculty.setDeleted(false);
        faculty.setDeletedAt(null);
        faculty.setDeletedBy(null);

        userRepository.findByEmail(normalizeEmail(faculty.getEmail()))
                .filter(user -> user.getRole() == Role.FACULTY)
                .ifPresent(user -> {
                        user.setActive(true);
                        userRepository.save(user);
                });

        return facultyRepository.save(faculty);
        }
}
