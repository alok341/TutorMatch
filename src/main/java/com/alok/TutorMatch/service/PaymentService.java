// com.alok.TutorMatch.service.PaymentService.java
package com.alok.TutorMatch.service;

import com.alok.TutorMatch.dto.response.AuthResponse;
import com.alok.TutorMatch.dto.response.PaymentResponse;
import com.alok.TutorMatch.model.Payment;
import com.alok.TutorMatch.model.enums.PaymentStatus;
import com.alok.TutorMatch.repository.PaymentRepository;
import com.alok.TutorMatch.repository.UserRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CoinService coinService;
    private final UserRepository userRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    public PaymentResponse createOrder(String userId, double amount) throws RazorpayException {
        log.info("Creating payment order for userId: {}, amount: ₹{}", userId, amount);

        RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

        int amountInPaise = (int) (amount * 100);  // Convert to paise
        String currency = "INR";
        String receipt = "COIN_" + UUID.randomUUID().toString().substring(0, 8);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);

        Order razorpayOrder = razorpayClient.orders.create(orderRequest);

        // Save payment record
        Payment payment = Payment.builder()
                .userId(userId)
                .razorpayOrderId(razorpayOrder.get("id"))
                .amount(amountInPaise)
                .currency(currency)
                .coinsAdded((int) amount)  // 1 coin = ₹1
                .status(PaymentStatus.PENDING)
                .receipt(receipt)
                .build();

        paymentRepository.save(payment);
        log.info("Razorpay order created: {} for user: {}", razorpayOrder.get("id"), userId);

        return PaymentResponse.builder()
                .razorpayOrderId(razorpayOrder.get("id"))
                .amount(amount)
                .coinsAdded((int) amount)
                .currency(currency)
                .receipt(receipt)
                .status("created")
                .build();
    }

    public boolean verifyPayment(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", razorpayOrderId);
            attributes.put("razorpay_payment_id", razorpayPaymentId);
            attributes.put("razorpay_signature", razorpaySignature);

            boolean isValidSignature = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);
            log.info("Payment verification for order {}: {}", razorpayOrderId, isValidSignature);

            if (isValidSignature) {
                Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                        .orElseThrow(() -> new RuntimeException("Payment record not found: " + razorpayOrderId));

                // Update payment status
                payment.setRazorpayPaymentId(razorpayPaymentId);
                payment.setRazorpaySignature(razorpaySignature);
                payment.setStatus(PaymentStatus.COMPLETED);
                paymentRepository.save(payment);

                // Add coins to user's wallet
                coinService.addCoins(
                        payment.getUserId(),
                        payment.getCoinsAdded(),
                        payment.getRazorpayOrderId(),
                        "Purchased " + payment.getCoinsAdded() + " coins via Razorpay"
                );

                log.info("Payment successful! Added {} coins to user: {}", payment.getCoinsAdded(), payment.getUserId());
                return true;
            }
            return false;

        } catch (Exception e) {
            log.error("Error verifying payment for order {}: {}", razorpayOrderId, e.getMessage());
            return false;
        }
    }

    public List<Payment> getUserPayments(String userId) {
        log.info("Fetching payment history for user: {}", userId);
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Payment getPaymentByOrderId(String orderId) {
        log.info("Fetching payment by orderId: {}", orderId);
        return paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }
}