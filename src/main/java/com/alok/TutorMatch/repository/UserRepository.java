package com.alok.TutorMatch.repository;


import com.alok.TutorMatch.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    // Find user by email (for login)
    Optional<User> findByEmail(String email);

    // Find user by phone (for future phone login)
    Optional<User> findByPhone(String phone);

    // Check if email exists (for duplicate validation)
    boolean existsByEmail(String email);

    // Check if phone exists (for duplicate validation)
    boolean existsByPhone(String phone);

    // Check if email exists for other users (for update)
    boolean existsByEmailAndIdNot(String email, String id);

    // Check if phone exists for other users (for update)
    boolean existsByPhoneAndIdNot(String phone, String id);
}