package com.alok.TutorMatch.model;

import com.alok.TutorMatch.model.enums.SubjectCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "subjects")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subject {

    @Id
    private String id;

    @Indexed(unique = true)
    private String name;  // e.g., "Data Structures", "Yoga", "Guitar"

    private SubjectCategory category;  // SCHOOL, ENGINEERING, MEDICAL, etc.

    private String description;  // For "OTHER" category - user describes what they want

    private boolean isActive;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;
}