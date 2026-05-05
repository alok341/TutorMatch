// com.alok.TutorMatch.service.DashboardService.java
package com.alok.TutorMatch.service;

import com.alok.TutorMatch.dto.response.CoinBalanceResponse;
import com.alok.TutorMatch.dto.response.DashboardResponse;
import com.alok.TutorMatch.dto.response.DashboardResponse.RecentActivity;
import com.alok.TutorMatch.dto.response.DashboardResponse.DashboardStats;
import com.alok.TutorMatch.exception.ResourceNotFoundException;
import com.alok.TutorMatch.model.User;
import com.alok.TutorMatch.model.enums.UserRole;
import com.alok.TutorMatch.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CoinService coinService;
    private final CoinTransactionRepository coinTransactionRepository;
    private final StudentViewRepository studentViewRepository;
    private final PaymentRepository paymentRepository;

    public DashboardResponse getDashboard(String userId) {
        log.info("Building dashboard for userId: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        DashboardResponse.DashboardResponseBuilder builder = DashboardResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name());

        // Check if profile is complete
        if (user.getRole() == UserRole.STUDENT) {
            studentRepository.findByUserId(userId).ifPresentOrElse(
                    student -> {
                        builder.isProfileComplete(student.isProfileComplete());
                        builder.profileId(student.getId());
                    },
                    () -> builder.isProfileComplete(false)
            );
        } else if (user.getRole() == UserRole.TEACHER) {
            teacherRepository.findByUserId(userId).ifPresentOrElse(
                    teacher -> {
                        builder.isProfileComplete(teacher.isProfileComplete());
                        builder.profileId(teacher.getId());
                    },
                    () -> builder.isProfileComplete(false)
            );
        }

        // Coin balance (for teachers)
        if (user.getRole() == UserRole.TEACHER) {
            CoinBalanceResponse coinBalance = coinService.getCoinBalance(userId);
            builder.currentBalance(coinBalance.getCurrentBalance());
            builder.freeViewsUsed(coinBalance.getFreeViewsUsed());
            builder.freeViewsRemaining(coinBalance.getFreeViewsRemaining());

            // Count unlocked students
            long unlockedCount = studentViewRepository.countByTeacherIdAndIsUnlockedTrue(userId);
            builder.totalStudentsUnlocked((int) unlockedCount);

            // Total available students
            long totalStudents = studentRepository.findByIsActiveTrue().size();
            builder.totalAvailableStudents(totalStudents);
        }

        // Recent activities
        List<RecentActivity> activities = getRecentActivities(userId, user.getRole());
        builder.recentActivities(activities);

        // Admin stats
        if (user.getRole() == UserRole.ADMIN) {
            DashboardStats stats = getAdminStats();
            builder.stats(stats);
        }

        return builder.build();
    }

    private List<RecentActivity> getRecentActivities(String userId, UserRole role) {
        List<RecentActivity> activities = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

        // Recent coin transactions
        coinTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .limit(5)
                .forEach(tx -> activities.add(RecentActivity.builder()
                        .type(tx.getType().name())
                        .description(tx.getDescription())
                        .date(tx.getCreatedAt().format(formatter))
                        .build()));

        // Recent student views (for teachers)
        if (role == UserRole.TEACHER) {
            studentViewRepository.findByTeacherIdOrderByViewedAtDesc(userId)
                    .stream()
                    .limit(5)
                    .forEach(view -> activities.add(RecentActivity.builder()
                            .type(view.isUnlocked() ? "UNLOCK" : "VIEW")
                            .description(view.isUnlocked() ? "Unlocked student profile" : "Viewed student profile (free)")
                            .date(view.getViewedAt().format(formatter))
                            .build()));
        }

        // Sort by most recent and limit to 10
        return activities.stream()
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .limit(10)
                .collect(Collectors.toList());
    }

    private DashboardStats getAdminStats() {
        long totalStudents = studentRepository.count();
        long totalTeachers = teacherRepository.count();
        long totalUnlocks = studentViewRepository.countByIsUnlockedTrue();
        long totalRevenue = paymentRepository.findAll().stream()
                .filter(p -> p.getStatus() == com.alok.TutorMatch.model.enums.PaymentStatus.COMPLETED)
                .mapToLong(p -> p.getAmount() / 100) // Convert paise to rupees
                .sum();

        return DashboardStats.builder()
                .totalStudents(totalStudents)
                .totalTeachers(totalTeachers)
                .totalUnlocks(totalUnlocks)
                .totalRevenue(totalRevenue)
                .build();
    }
}