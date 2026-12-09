
package com.attendance.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roll_no", nullable = false, unique = true)
    private String rollNo;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String email;

    private String department;

    private Integer semester;

    @JsonIgnore
    @Column(name = "face_image")
    private String faceImage;

    @Column(name = "face_enrollment_status", length = 20)
    private String faceEnrollmentStatus = "NOT_ENROLLED";

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private String deletedBy;

    @PrePersist
    public void setDefaultValues() {
        if (faceEnrollmentStatus == null || faceEnrollmentStatus.isBlank()) {
            faceEnrollmentStatus = "NOT_ENROLLED";
        }

        if (deletedAt == null && deletedBy == null) {
            deleted = false;
        }
    }
}
