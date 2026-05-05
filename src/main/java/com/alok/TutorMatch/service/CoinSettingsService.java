// service/CoinSettingsService.java
package com.alok.TutorMatch.service;

import com.alok.TutorMatch.model.CoinSettings;
import com.alok.TutorMatch.repository.CoinSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoinSettingsService {

    private final CoinSettingsRepository coinSettingsRepository;

    // Cache for quick access
    private CoinSettings cachedSettings;

    @PostConstruct
    public void init() {
        loadSettings();
    }

    public void loadSettings() {
        cachedSettings = coinSettingsRepository.findById("DEFAULT")
                .orElseGet(() -> {
                    // Create default settings if not exists
                    CoinSettings defaultSettings = CoinSettings.builder()
                            .id("DEFAULT")
                            .coinsPerUnlock(50)
                            .freeViewsLimit(2)
                            .minPurchaseAmount(200)
                            .build();
                    return coinSettingsRepository.save(defaultSettings);
                });
        log.info("Loaded coin settings: {}", cachedSettings);
    }

    public int getCoinsPerUnlock() {
        return cachedSettings.getCoinsPerUnlock();
    }

    public int getFreeViewsLimit() {
        return cachedSettings.getFreeViewsLimit();
    }

    public int getMinPurchaseAmount() {
        return cachedSettings.getMinPurchaseAmount();
    }

    public Map<String, Object> updateCoinPricing(Map<String, Object> pricing) {
        if (pricing.containsKey("coinsPerUnlock")) {
            Object value = pricing.get("coinsPerUnlock");
            if (value instanceof Number) {
                cachedSettings.setCoinsPerUnlock(((Number) value).intValue());
            }
        }

        if (pricing.containsKey("freeViewsLimit")) {
            Object value = pricing.get("freeViewsLimit");
            if (value instanceof Number) {
                cachedSettings.setFreeViewsLimit(((Number) value).intValue());
            }
        }

        if (pricing.containsKey("minPurchaseAmount")) {
            Object value = pricing.get("minPurchaseAmount");
            if (value instanceof Number) {
                cachedSettings.setMinPurchaseAmount(((Number) value).intValue());
            }
        }

        cachedSettings.setUpdatedAt(java.time.LocalDateTime.now());
        coinSettingsRepository.save(cachedSettings);

        // Update constants for backward compatibility
        updateConstants();

        Map<String, Object> response = new HashMap<>();
        response.put("coinsPerUnlock", cachedSettings.getCoinsPerUnlock());
        response.put("freeViewsLimit", cachedSettings.getFreeViewsLimit());
        response.put("minPurchaseAmount", cachedSettings.getMinPurchaseAmount());

        return response;
    }

    private void updateConstants() {
        // Update CoinConstants via reflection or restart
        // For dynamic updates without restart, use the service directly
        log.info("Coin settings updated: Coins/Unlock={}, Free Views={}, Min Purchase={}",
                cachedSettings.getCoinsPerUnlock(),
                cachedSettings.getFreeViewsLimit(),
                cachedSettings.getMinPurchaseAmount());
    }

    public Map<String, Object> getCurrentPricing() {
        Map<String, Object> pricing = new HashMap<>();
        pricing.put("coinsPerUnlock", cachedSettings.getCoinsPerUnlock());
        pricing.put("freeViewsLimit", cachedSettings.getFreeViewsLimit());
        pricing.put("minPurchaseAmount", cachedSettings.getMinPurchaseAmount());
        return pricing;
    }
}