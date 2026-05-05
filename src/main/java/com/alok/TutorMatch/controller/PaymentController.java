// com.alok.TutorMatch.controller.PaymentController.java
package com.alok.TutorMatch.controller;

import com.alok.TutorMatch.dto.request.CoinPurchaseRequest;
import com.alok.TutorMatch.dto.response.ApiResponse;
import com.alok.TutorMatch.dto.response.PaymentResponse;
import com.alok.TutorMatch.model.Payment;
import com.alok.TutorMatch.service.PaymentService;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    // Create order to buy coins
    @PostMapping("/create-order")
    public ResponseEntity<ApiResponse<PaymentResponse>> createOrder(
            Authentication authentication,
            @Valid @RequestBody CoinPurchaseRequest request) throws RazorpayException {

        log.info("Creating order for user: {}, amount: ₹{}", authentication.getName(), request.getAmount());

        String userId = authentication.getName();
        PaymentResponse paymentResponse = paymentService.createOrder(userId, request.getAmount());

        ApiResponse<PaymentResponse> response = ApiResponse.<PaymentResponse>builder()
                .success(true)
                .message("Order created successfully")
                .data(paymentResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    // Verify payment after Razorpay callback
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Map<String, String>>> verifyPayment(
            @RequestBody Map<String, String> request) throws RazorpayException {

        log.info("Verifying payment: {}", request);

        String razorpayOrderId = request.get("razorpay_order_id");
        String razorpayPaymentId = request.get("razorpay_payment_id");
        String razorpaySignature = request.get("razorpay_signature");

        if (Objects.isNull(razorpayOrderId) || Objects.isNull(razorpayPaymentId) || Objects.isNull(razorpaySignature)) {
            ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                    .success(false)
                    .message("Missing required payment details")
                    .build();
            return ResponseEntity.badRequest().body(response);
        }

        boolean isPaymentValid = paymentService.verifyPayment(razorpayOrderId, razorpayPaymentId, razorpaySignature);

        if (!isPaymentValid) {
            ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                    .success(false)
                    .message("Payment verification failed")
                    .build();
            return ResponseEntity.badRequest().body(response);
        }

        ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                .success(true)
                .message("Payment verified successfully! Coins added to your wallet.")
                .data(Map.of("status", "success"))
                .build();

        return ResponseEntity.ok(response);
    }

    // Get payment history
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<Payment>>> getPaymentHistory(Authentication authentication) {
        log.info("Fetching payment history for user: {}", authentication.getName());

        List<Payment> payments = paymentService.getUserPayments(authentication.getName());

        ApiResponse<List<Payment>> response = ApiResponse.<List<Payment>>builder()
                .success(true)
                .message("Payment history fetched")
                .data(payments)
                .build();

        return ResponseEntity.ok(response);
    }

    // Get payment by order ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<Payment>> getOrderDetails(@PathVariable String orderId) {
        log.info("Fetching order details: {}", orderId);

        Payment payment = paymentService.getPaymentByOrderId(orderId);

        ApiResponse<Payment> response = ApiResponse.<Payment>builder()
                .success(true)
                .message("Order details fetched")
                .data(payment)
                .build();

        return ResponseEntity.ok(response);
    }
}