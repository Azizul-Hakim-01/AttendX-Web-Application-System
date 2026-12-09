

package com.attendance.service;

import com.attendance.dto.StudentRequest;
import com.attendance.entity.Student;
import com.attendance.entity.User;
import com.attendance.entity.Faculty;
import com.attendance.enums.Role;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.FacultyRepository;
import com.attendance.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.time.LocalDateTime;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessControlService accessControlService;

    private static final Set<String> VALID_FACE_STATUSES = Set.of(
            "NOT_ENROLLED", "PENDING", "ENROLLED", "FAILED"
    );

    public StudentService(
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AccessControlService accessControlService) {
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessControlService = accessControlService;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAllByDeletedFalse();
    }

    public List<Student> getRecentlyDeletedStudents() {
        return studentRepository.findAllByDeletedTrue();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with id: " + id));
    }

    @Transactional
    public Student saveStudent(StudentRequest request) {
        String email = normalizeEmail(request.getEmail());

        validateProfile(request, null, email);

        if (request.getPassword() == null ||
                request.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required when creating a student account.");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account already exists with this email.");
        }

        Student student = new Student();
        student.setRollNo(request.getRollNo().trim());
        student.setName(request.getName().trim());
        student.setEmail(email);
        student.setDepartment(request.getDepartment());
        student.setSemester(request.getSemester());

        Student savedStudent = studentRepository.save(student);

        User user = new User();
        user.setName(savedStudent.getName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);

        userRepository.save(user);

        return savedStudent;
    }

    @Transactional
    public Student updateStudent(Long id, StudentRequest request) {
        Student student = getStudentById(id);

        String oldEmail = normalizeEmail(student.getEmail());
        String newEmail = normalizeEmail(request.getEmail());

        validateProfile(request, id, newEmail);

        User linkedUser = oldEmail == null ? null :
                userRepository.findByEmail(oldEmail).orElse(null);

        if (linkedUser != null && linkedUser.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException(
                    "The existing email is not linked to a student account.");
        }

        User emailOwner = userRepository.findByEmail(newEmail).orElse(null);

        if (emailOwner != null && emailOwner != linkedUser) {
            throw new IllegalArgumentException(
                    "This email is already used by another account.");
        }

        if (linkedUser == null &&
                (request.getPassword() == null ||
                        request.getPassword().isBlank())) {
            throw new IllegalArgumentException(
                    "Enter a password to create this student's login account.");
        }

        student.setRollNo(request.getRollNo().trim());
        student.setName(request.getName().trim());
        student.setEmail(newEmail);
        student.setDepartment(request.getDepartment());
        student.setSemester(request.getSemester());

        // Preserve faceImage and faceEnrollmentStatus.

        if (linkedUser == null) {
            User user = new User();
            user.setRole(Role.STUDENT);
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            linkedUser = user;
        } else if (request.getPassword() != null &&
                !request.getPassword().isBlank()) {
            linkedUser.setPassword(
                    passwordEncoder.encode(request.getPassword()));
        }

        linkedUser.setName(student.getName());
        linkedUser.setEmail(newEmail);

        userRepository.save(linkedUser);

        return studentRepository.save(student);
    }

    private void validateProfile(
            StudentRequest request, Long currentId, String email) {

        if (request.getRollNo() == null ||
                request.getRollNo().isBlank() ||
                request.getName() == null ||
                request.getName().isBlank() ||
                email == null ||
                email.isBlank()) {
            throw new IllegalArgumentException(
                    "Roll number, name and email are required.");
        }

        boolean duplicateRoll = studentRepository.existsByRollNo(
                request.getRollNo().trim());

        if (duplicateRoll) {
            Student existing = studentRepository.findByRollNo(
                    request.getRollNo().trim()).orElse(null);

            if (existing == null ||
                    !existing.getId().equals(currentId)) {
                throw new IllegalArgumentException(
                        "This roll number is already registered.");
            }
        }

        Student existingStudent = studentRepository.findByEmail(email)
                .orElse(null);

        if (existingStudent != null &&
                !existingStudent.getId().equals(currentId)) {
            throw new IllegalArgumentException(
                    "This email is already used by another student.");
        }

        if (facultyRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "This email is already used by a faculty member.");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? null :
                email.trim().toLowerCase(Locale.ROOT);
    }

    public Student updateFaceEnrollmentStatus(Long id, String status) {
        if (status == null || !VALID_FACE_STATUSES.contains(status)) {
            throw new IllegalArgumentException(
                    "Invalid face enrollment status: " + status);
        }

        Student student = getStudentById(id);
        student.setFaceEnrollmentStatus(status);
        return studentRepository.save(student);
    }

@Transactional
public void deleteStudent(Long id) {
    Student student = getStudentById(id);

    student.setDeleted(true);
    student.setDeletedAt(LocalDateTime.now());
    student.setDeletedBy(accessControlService.getCurrentEmail());

    userRepository.findByEmail(student.getEmail()).ifPresent(linkedUser -> {
        if (linkedUser.getRole() != Role.STUDENT) {
            throw new IllegalStateException(
                    "The linked account is not a student account.");
        }

        linkedUser.setActive(false);
        userRepository.save(linkedUser);
    });

    studentRepository.save(student);
}


@Transactional
public Student restoreStudent(Long id) {
    Student student = studentRepository.findByIdAndDeletedTrue(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Deleted student not found with id: " + id));

    userRepository.findByEmail(student.getEmail()).ifPresent(linkedUser -> {
        if (linkedUser.getRole() != Role.STUDENT) {
            throw new IllegalStateException(
                    "The linked account is not a student account.");
        }

        linkedUser.setActive(true);
        userRepository.save(linkedUser);
    });

    student.setDeleted(false);
    student.setDeletedAt(null);
    student.setDeletedBy(null);

    return studentRepository.save(student);
}

    public Student getByRollNo(String rollNo) {
        return studentRepository.findByRollNoAndDeletedFalse(rollNo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with Roll No: " + rollNo));
    }

    public List<Student> getByDepartment(String department) {
        return studentRepository.findByDepartmentAndDeletedFalse(department);
    }
}

