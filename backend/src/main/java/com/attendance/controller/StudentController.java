



package com.attendance.controller;

import com.attendance.dto.StudentRequest;
import com.attendance.entity.Student;
import com.attendance.service.StudentService;
import com.attendance.service.AccessControlService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "https://attendance-management-system-pink.vercel.app"
})
public class StudentController {

    private final StudentService studentService;
    private final AccessControlService accessControlService;

    public StudentController(
            StudentService studentService,
            AccessControlService accessControlService) {

        this.studentService = studentService;
        this.accessControlService = accessControlService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @GetMapping("/recently-deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Student> getRecentlyDeletedStudents() {
        return studentService.getRecentlyDeletedStudents();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public Student restoreStudent(@PathVariable Long id) {
        return studentService.restoreStudent(id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessControlService.canAccessStudent(#id)")
    public Student getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @PatchMapping("/{id}/face-enrollment-status")
    @PreAuthorize("hasRole('ADMIN')")
    public Student updateFaceEnrollmentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        return studentService.updateFaceEnrollmentStatus(
                id, request.get("status"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Student createStudent(@RequestBody StudentRequest request) {
        return studentService.saveStudent(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Student updateStudent(
            @PathVariable Long id,
            @RequestBody StudentRequest request) {

        return studentService.updateStudent(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return "Student deleted successfully";
    }

    @GetMapping("/roll/{rollNo}")
    @PreAuthorize("hasRole('ADMIN')")
    public Student getByRollNo(@PathVariable String rollNo) {
        return studentService.getByRollNo(rollNo);
    }

    @GetMapping("/department/{department}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Student> getByDepartment(
            @PathVariable String department) {
        return studentService.getByDepartment(department);
    }
}


