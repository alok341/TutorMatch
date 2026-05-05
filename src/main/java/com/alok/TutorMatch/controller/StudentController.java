
package com.alok.TutorMatch.controller;

import com.alok.TutorMatch.dto.request.StudentProfileRequest;
import com.alok.TutorMatch.dto.request.UnlockStudentRequest;
import com.alok.TutorMatch.dto.response.ApiResponse;
import com.alok.TutorMatch.dto.response.CoinBalanceResponse;
import com.alok.TutorMatch.dto.response.StudentResponse;
import com.alok.TutorMatch.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.alok.TutorMatch.dto.response.StudentDetailResponse;
import com.alok.TutorMatch.service.CoinService;
import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;
    private final CoinService coinService;

    public StudentController(StudentService studentService, CoinService coinService) {
        this.studentService = studentService;
        this.coinService = coinService;
    }

    // Create or Update Student Profile
    @PostMapping("/profile")
    public ResponseEntity<ApiResponse<StudentResponse>> createOrUpdateProfile(
            Authentication authentication,
            @Valid @RequestBody StudentProfileRequest request) {

        String userId = authentication.getName(); // Gets userId from JWT token

        StudentResponse studentResponse = studentService.createOrUpdateProfile(userId, request);

        ApiResponse<StudentResponse> response = ApiResponse.<StudentResponse>builder()
                .success(true)
                .message("Profile saved successfully")
                .data(studentResponse)
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Get own profile
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentResponse>> getProfile(Authentication authentication) {
        String userId = authentication.getName();

        StudentResponse studentResponse = studentService.getProfile(userId);

        ApiResponse<StudentResponse> response = ApiResponse.<StudentResponse>builder()
                .success(true)
                .message("Profile fetched successfully")
                .data(studentResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    // Get all active students (Teachers can browse)
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAllStudents() {
        List<StudentResponse> students = studentService.getAllActiveStudents();

        ApiResponse<List<StudentResponse>> response = ApiResponse.<List<StudentResponse>>builder()
                .success(true)
                .message("Students fetched successfully")
                .data(students)
                .build();

        return ResponseEntity.ok(response);
    }

    // Search students by city
    @GetMapping("/search/city")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> searchByCity(@RequestParam String city) {
        List<StudentResponse> students = studentService.searchByCity(city);

        ApiResponse<List<StudentResponse>> response = ApiResponse.<List<StudentResponse>>builder()
                .success(true)
                .message("Students found in " + city)
                .data(students)
                .build();

        return ResponseEntity.ok(response);
    }

    // Search students by class
    @GetMapping("/search/class")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> searchByClass(@RequestParam String studentClass) {
        List<StudentResponse> students = studentService.searchByClass(studentClass);

        ApiResponse<List<StudentResponse>> response = ApiResponse.<List<StudentResponse>>builder()
                .success(true)
                .message("Students found for class: " + studentClass)
                .data(students)
                .build();

        return ResponseEntity.ok(response);
    }

    // Get student by ID (Teacher clicks on student to view)
    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<StudentDetailResponse>> getStudentById(
            Authentication authentication,
            @PathVariable String studentId) {

        String userId = authentication.getName();

        // Get basic student info
        StudentResponse basicInfo = studentService.getStudentById(studentId);

        // Check if already unlocked
        boolean isUnlocked = coinService.isStudentUnlocked(userId, studentId);

        if (isUnlocked) {
            // Return full details
            StudentDetailResponse detailResponse = StudentDetailResponse.builder()
                    .id(basicInfo.getId())
                    .name(basicInfo.getName())
                    .studentClass(basicInfo.getStudentClass())
                    .subjectNames(basicInfo.getSubjectNames())
                    .address(basicInfo.getAddress())
                    .city(basicInfo.getCity())
                    .state(basicInfo.getState())
                    .pincode(basicInfo.getPincode())
                    .contactNumber(basicInfo.getContactNumber())
                    .alternateNumber(basicInfo.getAlternateNumber())
                    .isUnlocked(true)
                    .createdAt(basicInfo.getCreatedAt())
                    .build();

            ApiResponse<StudentDetailResponse> response = ApiResponse.<StudentDetailResponse>builder()
                    .success(true)
                    .message("Student details (Unlocked)")
                    .data(detailResponse)
                    .build();

            return ResponseEntity.ok(response);
        }

        // Check if free view available
        if (coinService.canViewForFree(userId)) {
            // Record free view
            coinService.recordFreeView(userId, studentId);

            // Return limited details (no address, no phone)
            StudentDetailResponse detailResponse = StudentDetailResponse.builder()
                    .id(basicInfo.getId())
                    .name(basicInfo.getName())
                    .studentClass(basicInfo.getStudentClass())
                    .subjectNames(basicInfo.getSubjectNames())
                    .city(basicInfo.getCity())
                    .state(basicInfo.getState())
                    .isUnlocked(false)
                    .createdAt(basicInfo.getCreatedAt())
                    .build();

            CoinBalanceResponse balance = coinService.getCoinBalance(userId);
            String message = String.format("Free preview (%d/%d used). Unlock with %d coins for full details.",
                    balance.getFreeViewsUsed(),
                    balance.getFreeViewsUsed() + balance.getFreeViewsRemaining() + 1,
                    50);

            ApiResponse<StudentDetailResponse> response = ApiResponse.<StudentDetailResponse>builder()
                    .success(true)
                    .message(message)
                    .data(detailResponse)
                    .build();

            return ResponseEntity.ok(response);
        }

        // No free views left - need to unlock
        StudentDetailResponse detailResponse = StudentDetailResponse.builder()
                .id(basicInfo.getId())
                .name(basicInfo.getName())
                .studentClass(basicInfo.getStudentClass())
                .subjectNames(basicInfo.getSubjectNames())
                .city(basicInfo.getCity())
                .state(basicInfo.getState())
                .isUnlocked(false)
                .createdAt(basicInfo.getCreatedAt())
                .build();

        ApiResponse<StudentDetailResponse> response = ApiResponse.<StudentDetailResponse>builder()
                .success(true)
                .message("Free views exhausted! Use 50 coins to unlock full details.")
                .data(detailResponse)
                .build();

        return ResponseEntity.ok(response);
    }
    @PostMapping("/unlock")
    public ResponseEntity<ApiResponse<StudentDetailResponse>> unlockStudent(
            Authentication authentication,
            @Valid @RequestBody UnlockStudentRequest request) {

        String userId = authentication.getName();

        // Deduct coins
        coinService.deductCoins(userId, request.getStudentId());

        // Get full student details
        StudentResponse basicInfo = studentService.getStudentById(request.getStudentId());

        StudentDetailResponse detailResponse = StudentDetailResponse.builder()
                .id(basicInfo.getId())
                .name(basicInfo.getName())
                .studentClass(basicInfo.getStudentClass())
                .subjectNames(basicInfo.getSubjectNames())
                .address(basicInfo.getAddress())
                .city(basicInfo.getCity())
                .state(basicInfo.getState())
                .pincode(basicInfo.getPincode())
                .contactNumber(basicInfo.getContactNumber())
                .alternateNumber(basicInfo.getAlternateNumber())
                .isUnlocked(true)
                .createdAt(basicInfo.getCreatedAt())
                .build();

        ApiResponse<StudentDetailResponse> response = ApiResponse.<StudentDetailResponse>builder()
                .success(true)
                .message("Student unlocked successfully! 50 coins deducted.")
                .data(detailResponse)
                .build();

        return ResponseEntity.ok(response);
    }
}