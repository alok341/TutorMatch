package com.alok.TutorMatch.dto.response;

import com.alok.TutorMatch.model.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String userId;
    private String name;
    private String email;
    private UserRole role;
    private String message;
}