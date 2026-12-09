
package com.attendance.controller;

import com.attendance.entity.Subject;
import com.attendance.entity.Faculty;
import com.attendance.service.SubjectService;
import com.attendance.service.AccessControlService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "https://attendance-management-system-pink.vercel.app"
})
public class SubjectController {

    private final SubjectService subjectService;
    private final AccessControlService accessControlService;

    public SubjectController(
            SubjectService subjectService,
            AccessControlService accessControlService) {
        this.subjectService = subjectService;
        this.accessControlService = accessControlService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public List<Subject> getAllSubjects() {
        if (accessControlService.isAdmin()) {
            return subjectService.getAllSubjects();
        }

        return accessControlService.getAccessibleSubjects();
    }

    @GetMapping("/recently-deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Subject> getRecentlyDeletedSubjects() {
        return subjectService.getRecentlyDeletedSubjects();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public Subject restoreSubject(@PathVariable Long id) {
        return subjectService.restoreSubject(id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessControlService.canAccessSubject(#id)")
    public Subject getSubjectById(@PathVariable Long id) {
        return subjectService.getSubjectById(id);
    }

    // Get faculty assigned to a subject
    @GetMapping("/{id}/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Faculty> getAssignedFaculty(@PathVariable Long id) {
        return subjectService.getAssignedFaculty(id);
    }

    // Assign or update faculty for a subject
    @PutMapping("/{id}/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    public Subject assignFaculty(
            @PathVariable Long id,
            @RequestBody List<Long> facultyIds) {
        return subjectService.assignFaculty(id, facultyIds);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Subject createSubject(@RequestBody Subject subject) {
        return subjectService.saveSubject(subject);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Subject updateSubject(
            @PathVariable Long id,
            @RequestBody Subject subject) {
        return subjectService.updateSubject(id, subject);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return "Subject deleted successfully";
    }
}
