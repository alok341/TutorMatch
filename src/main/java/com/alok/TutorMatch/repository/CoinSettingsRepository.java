// repository/CoinSettingsRepository.java
package com.alok.TutorMatch.repository;

import com.alok.TutorMatch.model.CoinSettings;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoinSettingsRepository extends MongoRepository<CoinSettings, String> {
}