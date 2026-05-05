package com.alok.TutorMatch.repository;


import com.alok.TutorMatch.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends MongoRepository<Student, String> {

    // Find student profile by userId (from User collection)
    Optional<Student> findByUserId(String userId);

    // Check if profile already exists for user
    boolean existsByUserId(String userId);

    // Search students by city
    List<Student> findByCityAndIsActiveTrue(String city);

    // Search students by class
    List<Student> findByStudentClassContainingIgnoreCaseAndIsActiveTrue(String studentClass);

    // Search students by subject
    List<Student> findBySubjectIdsContainingAndIsActiveTrue(String subjectId);

    // Find all active students
    List<Student> findByIsActiveTrue();
}