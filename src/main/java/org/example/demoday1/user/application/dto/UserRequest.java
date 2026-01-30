package org.example.demoday1.user.application.dto;

import lombok.Data;

@Data
public class UserRequest {
    private String password;
    private String email;
}
