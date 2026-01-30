package org.example.demoday1.user.application.dto;

public record UserResponse (Long id, String username, String token, String role, String email){
}
