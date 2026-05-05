// com.alok.TutorMatch.service.AdminService.java
package com.alok.TutorMatch.service;

import com.alok.TutorMatch.dto.request.CoinPricingRequest;
import com.alok.TutorMatch.dto.request.SubjectRequest;
import com.alok.TutorMatch.dto.request.UserStatusRequest;
import com.alok.TutorMatch.dto.response.AdminStatsResponse;
import com.alok.TutorMatch.dto.response.UserListResponse;
import com.alok.TutorMatch.exception.ResourceNotFoundException;
import com.alok.TutorMatch.model.Subject;
import com.alok.TutorMatch.model.User;
import com.alok.TutorMatch.model.enums.PaymentStatus;
import com.alok.TutorMatch.model.enums.SubjectCategory;
import com.alok.TutorMatch.repository.*;
import com.alok.TutorMatch.util.CoinConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final PaymentRepository paymentRepository;
    private final StudentViewRepository studentViewRepository;
    private final CoinSettingsService coinSettingsService;
    // ==================== USER MANAGEMENT ====================

    public List<UserListResponse> getAllUsers() {
        log.info("Admin fetching all users");

        return userRepository.findAll().stream()
                .map(this::mapToUserListResponse)
                .collect(Collectors.toList());
    }

    public List<UserListResponse> getUsersByRole(String role) {
        log.info("Admin fetching users by role: {}", role);

        return userRepository.findAll().stream()
                .filter(user -> user.getRole().name().equalsIgnoreCase(role))
                .map(this::mapToUserListResponse)
                .collect(Collectors.toList());
    }

    public String toggleUserStatus(UserStatusRequest request) {
        log.info("Admin toggling status for user: {}", request.getUserId());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setActive(request.isActive());
        userRepository.save(user);

        return request.isActive() ? "User activated successfully" : "User deactivated successfully";
    }

    // ==================== SUBJECT MANAGEMENT ====================

    public Subject addSubject(SubjectRequest request) {
        log.info("Admin adding subject: {}", request.getName());

        if (subjectRepository.existsByName(request.getName())) {
            throw new RuntimeException("Subject already exists: " + request.getName());
        }

        Subject subject = Subject.builder()
                .name(request.getName())
                .category(request.getCategory())
                .description(request.getDescription())
                .isActive(true)
                .build();

        return subjectRepository.save(subject);
    }

    public Subject updateSubject(String subjectId, SubjectRequest request) {
        log.info("Admin updating subject: {}", subjectId);

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        subject.setName(request.getName());
        subject.setCategory(request.getCategory());
        subject.setDescription(request.getDescription());

        return subjectRepository.save(subject);
    }
    public Map<String, Object> updateCoinPricing(Map<String, Object> pricing) {
        log.info("Updating coin pricing: {}", pricing);
        return coinSettingsService.updateCoinPricing(pricing);
    }

    public String deleteSubject(String subjectId) {
        log.info("Admin deleting subject: {}", subjectId);

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        subject.setActive(false);
        subjectRepository.save(subject);

        return "Subject deactivated successfully";
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    // ==================== COIN PRICING MANAGEMENT ====================

    public Map<String, Object> getCoinPricing() {
        Map<String, Object> pricing = new HashMap<>();
        pricing.put("coinsPerUnlock", CoinConstants.COINS_PER_UNLOCK);
        pricing.put("freeViewsLimit", CoinConstants.FREE_VIEWS_LIMIT);
        pricing.put("minPurchaseAmount", CoinConstants.MIN_PURCHASE_AMOUNT);
        return pricing;
    }

    // Note: Since CoinConstants are static final, 
    // to make them dynamic we'd need to store in DB
    // For now, returning current values

    // ==================== STATS ====================

    public AdminStatsResponse getStats() {
        log.info("Admin fetching platform stats");

        long totalStudents = studentRepository.count();
        long totalTeachers = teacherRepository.count();
        long totalUsers = userRepository.count();
        long totalAdmins = totalUsers - totalStudents - totalTeachers;
        long totalSubjects = subjectRepository.count();
        long totalFreeViews = studentViewRepository.countByIsUnlockedFalse();

        // Payment stats
        List<com.alok.TutorMatch.model.Payment> payments = paymentRepository.findAll();
        long totalPayments = payments.size();
        long completedPayments = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .count();
        long totalRevenue = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .mapToLong(p -> p.getAmount() / 100) // Convert paise to rupees
                .sum();

        long totalUnlocks = studentViewRepository.countByIsUnlockedTrue();

        // Users by role
        Map<String, Long> usersByRole = new HashMap<>();
        usersByRole.put("STUDENT", totalStudents);
        usersByRole.put("TEACHER", totalTeachers);
        usersByRole.put("ADMIN", totalAdmins);

        // Subjects by category
        Map<String, Long> subjectsByCategory = new HashMap<>();
        for (SubjectCategory category : SubjectCategory.values()) {
            long count = subjectRepository.findByCategoryAndIsActiveTrue(category).size();
            subjectsByCategory.put(category.name(), count);
        }

        return AdminStatsResponse.builder()
                .totalUsers(totalUsers)
                .totalStudents(totalStudents)
                .totalTeachers(totalTeachers)
                .totalAdmins(totalAdmins)
                .totalSubjects(totalSubjects)
                .totalPayments(totalPayments)
                .completedPayments(completedPayments)
                .totalRevenue(totalRevenue)
                .totalUnlocks(totalUnlocks)
                .totalFreeViews(totalFreeViews)
                .usersByRole(usersByRole)
                .subjectsByCategory(subjectsByCategory)
                .build();
    }

    // ==================== HELPER ====================

    private UserListResponse mapToUserListResponse(User user) {
        boolean isProfileComplete = false;

        if (user.getRole().name().equals("STUDENT")) {
            isProfileComplete = studentRepository.findByUserId(user.getId())
                    .map(s -> s.isProfileComplete())
                    .orElse(false);
        } else if (user.getRole().name().equals("TEACHER")) {
            isProfileComplete = teacherRepository.findByUserId(user.getId())
                    .map(t -> t.isProfileComplete())
                    .orElse(false);
        }

        return UserListResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .isActive(user.isActive())
                .isProfileComplete(isProfileComplete)
                .createdAt(user.getCreatedAt())
                .build();
    }
}