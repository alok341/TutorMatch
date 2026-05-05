// model/CoinSettings.java
package com.alok.TutorMatch.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "coin_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoinSettings {

    @Id
    private String id;  // Always "DEFAULT" for singleton

    @Builder.Default
    private int coinsPerUnlock = 50;

    @Builder.Default
    private int freeViewsLimit = 2;

    @Builder.Default
    private int minPurchaseAmount = 200;  // Minimum ₹200

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}