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
public class StudentResponse {

    private String id;
    private String userId;
    private String name;
    private String studentClass;
    private List<String> subjectNames;  // We'll resolve subject names from IDs
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String contactNumber;
    private String alternateNumber;
    private boolean isProfileComplete;
    private LocalDateTime createdAt;
}