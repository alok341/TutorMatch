// com.alok.TutorMatch.dto.response.CoinBalanceResponse.java
package com.alok.TutorMatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoinBalanceResponse {

    private String userId;
    private int totalCoinsEarned;   // Total coins ever purchased
    private int totalCoinsSpent;     // Total coins used for unlocking
    private int currentBalance;      // Available coins
    private int freeViewsUsed;       // Free views used (out of 2)
    private int freeViewsRemaining;  // Remaining free views
}