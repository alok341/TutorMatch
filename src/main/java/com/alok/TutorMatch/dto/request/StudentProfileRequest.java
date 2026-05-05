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
public class StudentProfileRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Class/Course is required")
    private String studentClass;  // e.g., "10th CBSE", "B.Tech 2nd Year", "NEET Aspirant"

    @NotEmpty(message = "At least one subject is required")
    private List<String> subjectIds;  // Selected subject IDs from Subject collection

    private String customSubject;  // If user selects "OTHER" category subject

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    private String state;

    @Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be 6 digits")
    private String pincode;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Contact number must be 10 digits")
    private String contactNumber;

    @Pattern(regexp = "^[0-9]{10}$", message = "Alternate number must be 10 digits")
    private String alternateNumber;
}
