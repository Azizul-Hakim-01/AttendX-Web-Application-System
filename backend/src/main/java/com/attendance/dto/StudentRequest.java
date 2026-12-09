package com.attendance.dto;

import lombok.Data;

@Data
public class StudentRequest {
    private String rollNo;
    private String name;
    private String email;
    private String department;
    private Integer semester;
    private String password;
}
