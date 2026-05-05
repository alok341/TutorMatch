// com.alok.TutorMatch.dto.response.AdminStatsResponse.java
package com.alok.TutorMatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminStatsResponse {

    private long totalUsers;
    private long totalStudents;
    private long totalTeachers;
    private long totalAdmins;
    private long totalSubjects;
    private long totalPayments;
    private long completedPayments;
    private long totalRevenue;  // In rupees
    private long totalUnlocks;
    private long totalFreeViews;

    private Map<String, Long> usersByRole;
    private Map<String, Long> subjectsByCategory;
}