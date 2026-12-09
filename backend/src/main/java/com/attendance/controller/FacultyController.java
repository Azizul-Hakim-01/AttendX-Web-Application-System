
package com.attendance.controller;

import com.attendance.dto.FacultyRequest;
import com.attendance.entity.Faculty;
import com.attendance.service.FacultyService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "https://attendance-management-system-pink.vercel.app"
})
@PreAuthorize("hasRole('ADMIN')")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public List<Faculty> getAllFaculty() {
        return facultyService.getAllFaculty();
    }

    @GetMapping("/recently-deleted")
    public List<Faculty> getRecentlyDeletedFaculty() {
        return facultyService.getRecentlyDeletedFaculty();
    }

    @PostMapping("/{id}/restore")
    public Faculty restoreFaculty(@PathVariable Long id) {
        return facultyService.restoreFaculty(id);
    }

    @GetMapping("/{id}")
    public Faculty getFacultyById(@PathVariable Long id) {
        return facultyService.getFacultyById(id);
    }

    @PostMapping
    public Faculty createFaculty(@RequestBody FacultyRequest request) {
        return facultyService.saveFaculty(request);
    }

    @PutMapping("/{id}")
    public Faculty updateFaculty(
            @PathVariable Long id,
            @RequestBody FacultyRequest request) {
        return facultyService.updateFaculty(id, request);
    }

    @DeleteMapping("/{id}")
    public String deleteFaculty(@PathVariable Long id) {
        facultyService.deleteFaculty(id);
        return "Faculty deleted successfully";
    }
}

