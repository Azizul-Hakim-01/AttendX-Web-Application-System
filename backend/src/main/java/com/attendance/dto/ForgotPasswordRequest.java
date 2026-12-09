package com.attendance.dto;

import lombok.Data;

@Data
public class ForgotPasswordRequest {

    private String role;

    private String email;
}
