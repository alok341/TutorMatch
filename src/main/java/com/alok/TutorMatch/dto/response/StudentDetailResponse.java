// com.alok.TutorMatch.dto.response.StudentDetailResponse.java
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
public class StudentDetailResponse {

    private String id;
    private String name;
    private String studentClass;
    private List<String> subjectNames;
    private String address;        // Full address (only after unlock)
    private String city;
    private String state;
    private String pincode;
    private String contactNumber;  // Full phone (only after unlock)
    private String alternateNumber;
    private boolean isUnlocked;    // true if teacher has unlocked
    private LocalDateTime createdAt;
}