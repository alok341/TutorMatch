
package com.alok.TutorMatch.controller;

import com.alok.TutorMatch.dto.request.TeacherProfileRequest;
import com.alok.TutorMatch.dto.response.ApiResponse;
import com.alok.TutorMatch.dto.response.TeacherResponse;
import com.alok.TutorMatch.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    // Create or Update Teacher Profile
    @PostMapping("/profile")
    public ResponseEntity<ApiResponse<TeacherResponse>> createOrUpdateProfile(
            Authentication authentication,
            @Valid @RequestBody TeacherProfileRequest request) {

        String userId = authentication.getName(); // Gets userId from JWT token

        TeacherResponse teacherResponse = teacherService.createOrUpdateProfile(userId, request);

        ApiResponse<TeacherResponse> response = ApiResponse.<TeacherResponse>builder()
                .success(true)
                .message("Profile saved successfully")
                .data(teacherResponse)
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Get own profile
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<TeacherResponse>> getProfile(Authentication authentication) {
        String userId = authentication.getName();

        TeacherResponse teacherResponse = teacherService.getProfile(userId);

        ApiResponse<TeacherResponse> response = ApiResponse.<TeacherResponse>builder()
                .success(true)
                .message("Profile fetched successfully")
                .data(teacherResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    // Get all active teachers (Students can browse)
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<TeacherResponse>>> getAllTeachers() {
        List<TeacherResponse> teachers = teacherService.getAllActiveTeachers();

        ApiResponse<List<TeacherResponse>> response = ApiResponse.<List<TeacherResponse>>builder()
                .success(true)
                .message("Teachers fetched successfully")
                .data(teachers)
                .build();

        return ResponseEntity.ok(response);
    }

    // Search teachers by city
    @GetMapping("/search/city")
    public ResponseEntity<ApiResponse<List<TeacherResponse>>> searchByCity(@RequestParam String city) {
        List<TeacherResponse> teachers = teacherService.searchByCity(city);

        ApiResponse<List<TeacherResponse>> response = ApiResponse.<List<TeacherResponse>>builder()
                .success(true)
                .message("Teachers found in " + city)
                .data(teachers)
                .build();

        return ResponseEntity.ok(response);
    }

    // Search teachers by subject
    @GetMapping("/search/subject")
    public ResponseEntity<ApiResponse<List<TeacherResponse>>> searchBySubject(@RequestParam String subjectId) {
        List<TeacherResponse> teachers = teacherService.searchBySubject(subjectId);

        ApiResponse<List<TeacherResponse>> response = ApiResponse.<List<TeacherResponse>>builder()
                .success(true)
                .message("Teachers found for subject")
                .data(teachers)
                .build();

        return ResponseEntity.ok(response);
    }

    // Search teachers by location/area
    @GetMapping("/search/location")
    public ResponseEntity<ApiResponse<List<TeacherResponse>>> searchByLocation(@RequestParam String location) {
        List<TeacherResponse> teachers = teacherService.searchByLocation(location);

        ApiResponse<List<TeacherResponse>> response = ApiResponse.<List<TeacherResponse>>builder()
                .success(true)
                .message("Teachers found in " + location)
                .data(teachers)
                .build();

        return ResponseEntity.ok(response);
    }

    // Get teacher by ID (Student clicks on teacher to view)
    @GetMapping("/{teacherId}")
    public ResponseEntity<ApiResponse<TeacherResponse>> getTeacherById(@PathVariable String teacherId) {
        TeacherResponse teacherResponse = teacherService.getTeacherById(teacherId);

        ApiResponse<TeacherResponse> response = ApiResponse.<TeacherResponse>builder()
                .success(true)
                .message("Teacher details fetched")
                .data(teacherResponse)
                .build();

        return ResponseEntity.ok(response);
    }
}