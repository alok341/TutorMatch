// com.alok.TutorMatch.controller.DashboardController.java
package com.alok.TutorMatch.controller;

import com.alok.TutorMatch.dto.response.ApiResponse;
import com.alok.TutorMatch.dto.response.DashboardResponse;
import com.alok.TutorMatch.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(Authentication authentication) {
        String userId = authentication.getName();
        log.info("Fetching dashboard for user: {}", userId);

        DashboardResponse dashboard = dashboardService.getDashboard(userId);

        ApiResponse<DashboardResponse> response = ApiResponse.<DashboardResponse>builder()
                .success(true)
                .message("Dashboard fetched successfully")
                .data(dashboard)
                .build();

        return ResponseEntity.ok(response);
    }
}