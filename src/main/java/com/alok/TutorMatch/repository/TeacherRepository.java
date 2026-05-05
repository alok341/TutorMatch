
package com.alok.TutorMatch.repository;

import com.alok.TutorMatch.model.Teacher;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends MongoRepository<Teacher, String> {

    // Find teacher profile by userId
    Optional<Teacher> findByUserId(String userId);

    // Check if profile exists
    boolean existsByUserId(String userId);

    // Find all active teachers
    List<Teacher> findByIsActiveTrue();

    // Search teachers by city
    List<Teacher> findByCityAndIsActiveTrue(String city);

    // Search teachers by subject
    List<Teacher> findBySubjectIdsContainingAndIsActiveTrue(String subjectId);

    // Search by location/area
    List<Teacher> findByLocationContainingIgnoreCaseAndIsActiveTrue(String location);
}