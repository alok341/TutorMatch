package com.alok.TutorMatch.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;  // Reference to User collection

    private String name;

    private String studentClass;

    private List<String> subjectIds;  // References to Subject collection

    private String address;

    private String city;

    private String state;

    private String pincode;

    private String contactNumber;

    private String alternateNumber;

    private boolean isProfileComplete;

    @Builder.Default
    private boolean isActive = true;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;
}