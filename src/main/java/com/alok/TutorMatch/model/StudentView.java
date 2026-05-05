package com.alok.TutorMatch.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "student_views")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentView {

    @Id
    private String id;

    private String teacherId;  // Teacher's userId

    private String studentId;  // Student being viewed

    private boolean isUnlocked;  // false = free view, true = paid/coin unlocked

    @Builder.Default
    private LocalDateTime viewedAt = LocalDateTime.now();
}