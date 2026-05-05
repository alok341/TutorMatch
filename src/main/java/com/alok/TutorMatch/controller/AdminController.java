// com.alok.TutorMatch.controller.AdminController.java
package com.alok.TutorMatch.controller;

import com.alok.TutorMatch.dto.request.SubjectRequest;
import com.alok.TutorMatch.dto.request.UserStatusRequest;
import com.alok.TutorMatch.dto.response.AdminStatsResponse;
import com.alok.TutorMatch.dto.response.ApiResponse;
import com.alok.TutorMatch.dto.response.UserListResponse;
import com.alok.TutorMatch.model.Subject;
import com.alok.TutorMatch.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;

    // ==================== DASHBOARD STATS ====================

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getStats() {
        AdminStatsResponse stats = adminService.getStats();

        return ResponseEntity.ok(ApiResponse.<AdminStatsResponse>builder()
                .success(true)
                .message("Admin stats fetched")
                .data(stats)
                .build());
    }

    // ==================== USER MANAGEMENT ====================

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserListResponse>>> getAllUsers(
            @RequestParam(required = false) String role) {

        List<UserListResponse> users;
        if (role != null && !role.isEmpty()) {
            users = adminService.getUsersByRole(role);
        } else {
            users = adminService.getAllUsers();
        }

        return ResponseEntity.ok(ApiResponse.<List<UserListResponse>>builder()
                .success(true)
                .message("Users fetched successfully")
                .data(users)
                .build());
    }

    @PutMapping("/users/status")
    public ResponseEntity<ApiResponse<String>> toggleUserStatus(
            @Valid @RequestBody UserStatusRequest request) {

        String message = adminService.toggleUserStatus(request);

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message(message)
                .build());
    }

    // ==================== SUBJECT MANAGEMENT ====================

    @PostMapping("/subjects")
    public ResponseEntity<ApiResponse<Subject>> addSubject(
            @Valid @RequestBody SubjectRequest request) {

        Subject subject = adminService.addSubject(request);

        return ResponseEntity.ok(ApiResponse.<Subject>builder()
                .success(true)
                .message("Subject added successfully")
                .data(subject)
                .build());
    }

    @PutMapping("/subjects/{subjectId}")
    public ResponseEntity<ApiResponse<Subject>> updateSubject(
            @PathVariable String subjectId,
            @Valid @RequestBody SubjectRequest request) {

        Subject subject = adminService.updateSubject(subjectId, request);

        return ResponseEntity.ok(ApiResponse.<Subject>builder()
                .success(true)
                .message("Subject updated successfully")
                .data(subject)
                .build());
    }

    @DeleteMapping("/subjects/{subjectId}")
    public ResponseEntity<ApiResponse<String>> deleteSubject(@PathVariable String subjectId) {
        String message = adminService.deleteSubject(subjectId);

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message(message)
                .build());
    }

    @GetMapping("/subjects")
    public ResponseEntity<ApiResponse<List<Subject>>> getAllSubjects() {
        List<Subject> subjects = adminService.getAllSubjects();

        return ResponseEntity.ok(ApiResponse.<List<Subject>>builder()
                .success(true)
                .message("Subjects fetched successfully")
                .data(subjects)
                .build());
    }

    // ==================== COIN PRICING ====================

    @GetMapping("/coin-pricing")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCoinPricing() {
        Map<String, Object> pricing = adminService.getCoinPricing();

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Coin pricing fetched")
                .data(pricing)
                .build());
    }
    @PutMapping("/coin-pricing")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateCoinPricing(
            @Valid @RequestBody Map<String, Object> pricing) {
        log.info("Admin updating coin pricing: {}", pricing);

        try {
            Map<String, Object> updatedPricing = adminService.updateCoinPricing(pricing);

            ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                    .success(true)
                    .message("Coin pricing updated successfully")
                    .data(updatedPricing)
                    .build();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to update coin pricing: {}", e.getMessage());

            ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Failed to update coin pricing: " + e.getMessage())
                    .build();

            return ResponseEntity.badRequest().body(response);
        }
    }
}