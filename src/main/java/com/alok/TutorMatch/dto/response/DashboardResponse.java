// com.alok.TutorMatch.dto.response.DashboardResponse.java
package com.alok.TutorMatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {

    // User info
    private String userId;
    private String name;
    private String email;
    private String role;

    // Profile info
    private boolean isProfileComplete;
    private String profileId;  // Student or Teacher profile ID

    // Coin info (for teachers)
    private int currentBalance;
    private int freeViewsUsed;
    private int freeViewsRemaining;
    private int totalStudentsUnlocked;

    // Stats (for teachers)
    private long totalAvailableStudents;

    // Recent activity
    private List<RecentActivity> recentActivities;

    // Quick stats
    private DashboardStats stats;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentActivity {
        private String type;  // VIEW, UNLOCK, PURCHASE, PROFILE_UPDATE
        private String description;
        private String date;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DashboardStats {
        private long totalStudents;
        private long totalTeachers;
        private long totalUnlocks;
        private long totalRevenue;
    }
}