

package com.attendance.controller;

import com.attendance.entity.AttendancePrediction;
import com.attendance.service.AttendancePredictionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/predictions")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "https://attendance-management-system-pink.vercel.app"
})
public class AttendancePredictionController {

    private final AttendancePredictionService attendancePredictionService;

    public AttendancePredictionController(
            AttendancePredictionService attendancePredictionService) {

        this.attendancePredictionService =
                attendancePredictionService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")

    // GET ALL PREDICTIONS
    @GetMapping
    public List<AttendancePrediction> getAllPredictions() {
        return attendancePredictionService.getAllPredictions();
    }

    // GET PREDICTIONS BY STUDENT
    @GetMapping("/student/{studentId}")
    @PreAuthorize("@accessControlService.canAccessStudent(#studentId)")
    public List<AttendancePrediction> getPredictionsByStudent(
            @PathVariable Long studentId) {

        return attendancePredictionService
                .getPredictionsByStudent(studentId);
    }

    // GENERATE SUBJECT-WISE PREDICTIONS FOR ONE STUDENT
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/generate/{studentId}")
    public List<AttendancePrediction> generatePrediction(
            @PathVariable Long studentId) {

        return attendancePredictionService
                .generatePrediction(studentId);
    }

    // GENERATE SUBJECT-WISE PREDICTIONS FOR ALL STUDENTS
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/generate-all")
    public String generateAllPredictions() {

        attendancePredictionService.generateAllPredictions();

        return "Subject-wise predictions generated successfully";
    }

    // CREATE MANUALLY
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public AttendancePrediction createPrediction(
            @RequestBody AttendancePrediction prediction) {

        return attendancePredictionService.savePrediction(prediction);
    }

    // DELETE
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deletePrediction(@PathVariable Long id) {

        attendancePredictionService.deletePrediction(id);

        return "Prediction deleted successfully";
    }
}


