// com.alok.TutorMatch.dto.request.UnlockStudentRequest.java
package com.alok.TutorMatch.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnlockStudentRequest {

    @NotBlank(message = "Student ID is required")
    private String studentId;
}