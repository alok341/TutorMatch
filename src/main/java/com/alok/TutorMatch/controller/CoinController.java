// com.alok.TutorMatch.controller.CoinController.java
package com.alok.TutorMatch.controller;

import com.alok.TutorMatch.dto.response.ApiResponse;
import com.alok.TutorMatch.dto.response.CoinBalanceResponse;
import com.alok.TutorMatch.service.CoinService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coins")
@RequiredArgsConstructor
public class CoinController {

    private final CoinService coinService;

    // Get coin balance and free view status
    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<CoinBalanceResponse>> getBalance(Authentication authentication) {
        String userId = authentication.getName();

        CoinBalanceResponse balance = coinService.getCoinBalance(userId);

        ApiResponse<CoinBalanceResponse> response = ApiResponse.<CoinBalanceResponse>builder()
                .success(true)
                .message("Coin balance fetched successfully")
                .data(balance)
                .build();

        return ResponseEntity.ok(response);
    }
}