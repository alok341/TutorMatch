// com.alok.TutorMatch.dto.response.UserListResponse.java
package com.alok.TutorMatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserListResponse {

    private String id;
    private String name;
    private String email;
    private String phone;
    private String role;
    private boolean isActive;
    private boolean isProfileComplete;
    private LocalDateTime createdAt;
}