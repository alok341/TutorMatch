// com.alok.TutorMatch.dto.response.TeacherResponse.java
package com.alok.TutorMatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherResponse {

    private String id;
    private String userId;
    private String name;
    private String qualification;
    private String experience;
    private List<String> subjectNames;  // Resolved subject names
    private String bio;
    private String location;
    private String city;
    private String state;
    private String contactNumber;
    private String alternateNumber;
    private boolean isProfileComplete;
    private LocalDateTime createdAt;
}