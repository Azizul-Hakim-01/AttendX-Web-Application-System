package com.attendance.dto;

import lombok.Data;

@Data
public class FacultyRequest {
    private String name;
    private String email;
    private String department;
    private String password;
}
