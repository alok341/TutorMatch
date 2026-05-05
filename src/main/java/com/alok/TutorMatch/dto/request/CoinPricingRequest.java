// com.alok.TutorMatch.dto.request.CoinPricingRequest.java
package com.alok.TutorMatch.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoinPricingRequest {

    @NotNull(message = "Coins per unlock is required")
    @Min(value = 1, message = "Minimum 1 coin per unlock")
    private int coinsPerUnlock;

    @NotNull(message = "Free views limit is required")
    @Min(value = 0, message = "Free views limit cannot be negative")
    private int freeViewsLimit;

    @NotNull(message = "Minimum purchase amount is required")
    @Min(value = 1, message = "Minimum purchase amount must be at least ₹1")
    private double minPurchaseAmount;
}