package com.alok.TutorMatch.model;

import com.alok.TutorMatch.model.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "coin_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoinTransaction {

    @Id
    private String id;

    private String userId;  // Teacher's userId

    private TransactionType type;  // CREDIT or DEBIT

    private int amount;  // Number of coins

    private String description;  // e.g., "Purchased 200 coins", "Unlocked student Alok"

    private String referenceId;  // Payment ID or Student ID

    private int balanceAfter;  // Remaining balance after transaction

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}