package com.attendance.controller;

import com.attendance.dto.InternalStudentResponse;
import com.attendance.entity.Student;
import com.attendance.service.StudentService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/internal/students")
@PreAuthorize("hasRole('INTERNAL_SERVICE')")
public class InternalStudentController {

    private final StudentService studentService;

    public InternalStudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public List<InternalStudentResponse> getAllStudents() {
        return studentService.getAllStudents()
                .stream()
                .map(InternalStudentResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public InternalStudentResponse getStudentById(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        return InternalStudentResponse.from(student);
    }

    @PatchMapping("/{id}/face-enrollment-status")
    public InternalStudentResponse updateFaceEnrollmentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Student student = studentService.updateFaceEnrollmentStatus(
                id,
                request.get("status")
        );

        return InternalStudentResponse.from(student);
    }
}