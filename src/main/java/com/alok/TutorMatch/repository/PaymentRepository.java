// com.alok.TutorMatch.repository.PaymentRepository.java
package com.alok.TutorMatch.repository;

import com.alok.TutorMatch.model.Payment;
import com.alok.TutorMatch.model.enums.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {


    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    // Find payment by receipt number
    Optional<Payment> findByReceipt(String receipt);

    // Get all payments for a user
    List<Payment> findByUserIdOrderByCreatedAtDesc(String userId);

    // Get payments by status
    List<Payment> findByStatus(PaymentStatus status);
}