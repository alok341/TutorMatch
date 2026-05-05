// com.alok.TutorMatch.dto.response.PaymentResponse.java
package com.alok.TutorMatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {

    private String razorpayOrderId;
    private double amount;
    private int coinsAdded;
    private String currency;
    private String receipt;
    private String status;
}