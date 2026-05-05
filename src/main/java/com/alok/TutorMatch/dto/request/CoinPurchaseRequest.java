// com.alok.TutorMatch.dto.request.CoinPurchaseRequest.java
package com.alok.TutorMatch.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoinPurchaseRequest {

    @NotNull(message = "Amount is required")
    @Min(value = 200, message = "Minimum purchase amount is ₹200")
    private double amount;  // In Rupees (₹200, ₹500, ₹1000)
}