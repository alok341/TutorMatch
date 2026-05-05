// com.alok.TutorMatch.dto.request.SubjectRequest.java
package com.alok.TutorMatch.dto.request;

import com.alok.TutorMatch.model.enums.SubjectCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectRequest {

    @NotBlank(message = "Subject name is required")
    private String name;

    @NotNull(message = "Category is required")
    private SubjectCategory category;

    private String description;
}