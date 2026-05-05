
package com.alok.TutorMatch.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherProfileRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Qualification is required")
    private String qualification;

    @NotBlank(message = "Experience is required")
    private String experience;

    @NotEmpty(message = "At least one subject is required")
    private List<String> subjectIds;  // Subjects teacher can teach

    private String bio;

    @NotBlank(message = "Location/Area is required")
    private String location;

    @NotBlank(message = "City is required")
    private String city;

    private String state;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Contact number must be 10 digits")
    private String contactNumber;

    @Pattern(regexp = "^[0-9]{10}$", message = "Alternate number must be 10 digits")
    private String alternateNumber;
}