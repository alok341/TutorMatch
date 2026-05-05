// com.alok.TutorMatch.service.CoinService.java
package com.alok.TutorMatch.service;

import com.alok.TutorMatch.dto.response.CoinBalanceResponse;
import com.alok.TutorMatch.exception.InsufficientCoinsException;
import com.alok.TutorMatch.model.CoinTransaction;
import com.alok.TutorMatch.model.StudentView;
import com.alok.TutorMatch.model.enums.TransactionType;
import com.alok.TutorMatch.repository.CoinTransactionRepository;
import com.alok.TutorMatch.repository.StudentViewRepository;
import com.alok.TutorMatch.util.CoinConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoinService {

    private final CoinTransactionRepository coinTransactionRepository;
    private final StudentViewRepository studentViewRepository;

    // Get coin balance for a teacher
    public CoinBalanceResponse getCoinBalance(String userId) {
        // Get all transactions
        List<CoinTransaction> transactions = coinTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId);

        // Calculate totals
        int totalCredits = transactions.stream()
                .filter(t -> t.getType() == TransactionType.CREDIT)
                .mapToInt(CoinTransaction::getAmount)
                .sum();

        int totalDebits = transactions.stream()
                .filter(t -> t.getType() == TransactionType.DEBIT)
                .mapToInt(CoinTransaction::getAmount)
                .sum();

        int currentBalance = totalCredits - totalDebits;

        // Get free views info
        long freeViewsUsed = studentViewRepository.countByTeacherIdAndIsUnlockedFalse(userId);
        int freeViewsRemaining = Math.max(0, CoinConstants.FREE_VIEWS_LIMIT - (int) freeViewsUsed);

        return CoinBalanceResponse.builder()
                .userId(userId)
                .totalCoinsEarned(totalCredits)
                .totalCoinsSpent(totalDebits)
                .currentBalance(currentBalance)
                .freeViewsUsed((int) freeViewsUsed)
                .freeViewsRemaining(freeViewsRemaining)
                .build();
    }

    // Add coins (after successful payment)
    public void addCoins(String userId, int coins, String paymentId, String description) {
        // Get current balance for recording
        int currentBalance = getCoinBalance(userId).getCurrentBalance();

        CoinTransaction transaction = CoinTransaction.builder()
                .userId(userId)
                .type(TransactionType.CREDIT)
                .amount(coins)
                .description(description)
                .referenceId(paymentId)
                .balanceAfter(currentBalance + coins)
                .build();

        coinTransactionRepository.save(transaction);
        log.info("Added {} coins to user: {}. New balance: {}", coins, userId, currentBalance + coins);
    }

    // Deduct coins for unlocking student
    public void deductCoins(String userId, String studentId) {
        CoinBalanceResponse balance = getCoinBalance(userId);

        // Check if enough coins
        if (balance.getCurrentBalance() < CoinConstants.COINS_PER_UNLOCK) {
            throw new InsufficientCoinsException(
                    "Insufficient coins! You have " + balance.getCurrentBalance() +
                            " coins. Need " + CoinConstants.COINS_PER_UNLOCK + " coins to unlock."
            );
        }

        // Check if already unlocked
        if (studentViewRepository.existsByTeacherIdAndStudentIdAndIsUnlockedTrue(userId, studentId)) {
            throw new IllegalStateException("Student already unlocked!");
        }

        // Deduct coins
        int newBalance = balance.getCurrentBalance() - CoinConstants.COINS_PER_UNLOCK;

        CoinTransaction transaction = CoinTransaction.builder()
                .userId(userId)
                .type(TransactionType.DEBIT)
                .amount(CoinConstants.COINS_PER_UNLOCK)
                .description("Unlocked student profile")
                .referenceId(studentId)
                .balanceAfter(newBalance)
                .build();

        coinTransactionRepository.save(transaction);
        log.info("Deducted {} coins from user: {} for student: {}", CoinConstants.COINS_PER_UNLOCK, userId, studentId);

        // Mark student as unlocked
        StudentView studentView = studentViewRepository
                .findByTeacherIdAndStudentId(userId, studentId)
                .orElse(StudentView.builder()
                        .teacherId(userId)
                        .studentId(studentId)
                        .build());

        studentView.setUnlocked(true);
        studentViewRepository.save(studentView);
    }

    // Check if teacher can view for free
    public boolean canViewForFree(String userId) {
        long freeViewsUsed = studentViewRepository.countByTeacherIdAndIsUnlockedFalse(userId);
        return freeViewsUsed < CoinConstants.FREE_VIEWS_LIMIT;
    }

    // Record a free view
    public void recordFreeView(String userId, String studentId) {
        // Check if already viewed
        if (studentViewRepository.findByTeacherIdAndStudentId(userId, studentId).isPresent()) {
            return; // Already viewed
        }

        StudentView studentView = StudentView.builder()
                .teacherId(userId)
                .studentId(studentId)
                .isUnlocked(false)
                .build();

        studentViewRepository.save(studentView);
        log.info("Free view recorded: Teacher: {}, Student: {}", userId, studentId);
    }

    // Check if student is unlocked by teacher
    public boolean isStudentUnlocked(String userId, String studentId) {
        return studentViewRepository.existsByTeacherIdAndStudentIdAndIsUnlockedTrue(userId, studentId);
    }
}