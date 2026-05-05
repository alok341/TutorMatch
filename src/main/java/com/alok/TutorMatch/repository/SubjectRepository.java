package com.alok.TutorMatch.repository;


import com.alok.TutorMatch.model.Subject;
import com.alok.TutorMatch.model.enums.SubjectCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends MongoRepository<Subject, String> {

    // Find subject by name
    Optional<Subject> findByName(String name);

    // Find subjects by category
    List<Subject> findByCategory(SubjectCategory category);

    // Find all active subjects
    List<Subject> findByIsActiveTrue();

    // Find active subjects by category
    List<Subject> findByCategoryAndIsActiveTrue(SubjectCategory category);

    // Check if subject name exists
    boolean existsByName(String name);

    // Search subjects by name (for autocomplete)
    List<Subject> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
}