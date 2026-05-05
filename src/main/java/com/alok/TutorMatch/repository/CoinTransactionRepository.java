// com.alok.TutorMatch.repository.CoinTransactionRepository.java
package com.alok.TutorMatch.repository;

import com.alok.TutorMatch.model.CoinTransaction;
import com.alok.TutorMatch.model.enums.TransactionType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoinTransactionRepository extends MongoRepository<CoinTransaction, String> {

    // Get all transactions for a user
    List<CoinTransaction> findByUserIdOrderByCreatedAtDesc(String userId);

    // Get transactions by type
    List<CoinTransaction> findByUserIdAndType(String userId, TransactionType type);

    // Get total credits for a user
    List<CoinTransaction> findByUserIdAndType(String userId, TransactionType type, org.springframework.data.domain.Sort sort);

    // Check if student already unlocked by teacher
    boolean existsByUserIdAndReferenceIdAndType(String userId, String studentId, TransactionType type);
}