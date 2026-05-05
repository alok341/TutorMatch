// com.alok.TutorMatch.repository.StudentViewRepository.java
package com.alok.TutorMatch.repository;

import com.alok.TutorMatch.model.StudentView;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentViewRepository extends MongoRepository<StudentView, String> {

    // Get all views by a teacher
    List<StudentView> findByTeacherIdOrderByViewedAtDesc(String teacherId);

    // Check if teacher already viewed this student
    Optional<StudentView> findByTeacherIdAndStudentId(String teacherId, String studentId);

    // Count free views used by teacher (isUnlocked = false)
    long countByTeacherIdAndIsUnlockedFalse(String teacherId);

    // Get all unlocked views by teacher
    List<StudentView> findByTeacherIdAndIsUnlockedTrue(String teacherId);

    // Check if student is already unlocked by teacher
    boolean existsByTeacherIdAndStudentIdAndIsUnlockedTrue(String teacherId, String studentId);

    long countByTeacherIdAndIsUnlockedTrue(String userId);

    long countByIsUnlockedTrue();

    long countByIsUnlockedFalse();
}