// com.alok.TutorMatch.model.Payment.java
package com.alok.TutorMatch.model;

import com.alok.TutorMatch.model.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "payments")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Payment {

    @Id
    @JsonProperty("_id")
    private String id;

    private String userId;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;

    private Integer amount;  // Amount in paise (e.g., 20000 = ₹200)
    private String currency;  // INR
    private int coinsAdded;   // Coins credited (e.g., 200)

    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    private String receipt;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}