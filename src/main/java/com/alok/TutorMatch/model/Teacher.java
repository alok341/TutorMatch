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

@Document(collection = "teachers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Teacher {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;  // Reference to User collection

    private String name;

    private String qualification;  // e.g., "M.Sc. Mathematics", "B.Tech CSE"

    private String experience;  // e.g., "5 years", "2 years"

    private List<String> subjectIds;  // Subjects teacher can teach

    private String bio;  // Short description about teaching style

    private String location;  // Area/locality

    private String city;

    private String state;

    private String contactNumber;

    private String alternateNumber;

    private boolean isProfileComplete;

    @Builder.Default
    private boolean isActive = true;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;
}