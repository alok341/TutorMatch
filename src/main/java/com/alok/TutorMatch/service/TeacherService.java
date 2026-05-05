package com.alok.TutorMatch.service;

import com.alok.TutorMatch.dto.request.TeacherProfileRequest;
import com.alok.TutorMatch.dto.response.TeacherResponse;
import com.alok.TutorMatch.exception.ResourceNotFoundException;
import com.alok.TutorMatch.model.Subject;
import com.alok.TutorMatch.model.Teacher;
import com.alok.TutorMatch.repository.SubjectRepository;
import com.alok.TutorMatch.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;

    // Create or Update Teacher Profile
    public TeacherResponse createOrUpdateProfile(String userId, TeacherProfileRequest request) {
        log.info("Creating/Updating teacher profile for userId: {}", userId);

        // Check if profile already exists
        Teacher teacher = teacherRepository.findByUserId(userId)
                .orElse(Teacher.builder().userId(userId).build());

        // Update fields
        teacher.setName(request.getName());
        teacher.setQualification(request.getQualification());
        teacher.setExperience(request.getExperience());
        teacher.setSubjectIds(request.getSubjectIds());
        teacher.setBio(request.getBio());
        teacher.setLocation(request.getLocation());
        teacher.setCity(request.getCity());
        teacher.setState(request.getState());
        teacher.setContactNumber(request.getContactNumber());
        teacher.setAlternateNumber(request.getAlternateNumber());
        teacher.setProfileComplete(true);
        teacher.setUpdatedAt(LocalDateTime.now());

        Teacher savedTeacher = teacherRepository.save(teacher);
        log.info("Teacher profile saved: {}", savedTeacher.getId());

        return mapToResponse(savedTeacher);
    }

    // Get own profile
    public TeacherResponse getProfile(String userId) {
        Teacher teacher = teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher profile not found. Please create your profile first."));

        return mapToResponse(teacher);
    }

    // Get teacher by ID
    public TeacherResponse getTeacherById(String teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        return mapToResponse(teacher);
    }

    // Get all active teachers
    public List<TeacherResponse> getAllActiveTeachers() {
        List<Teacher> teachers = teacherRepository.findByIsActiveTrue();
        return teachers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Search teachers by city
    public List<TeacherResponse> searchByCity(String city) {
        List<Teacher> teachers = teacherRepository.findByCityAndIsActiveTrue(city);
        return teachers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Search teachers by subject
    public List<TeacherResponse> searchBySubject(String subjectId) {
        List<Teacher> teachers = teacherRepository.findBySubjectIdsContainingAndIsActiveTrue(subjectId);
        return teachers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Search teachers by location/area
    public List<TeacherResponse> searchByLocation(String location) {
        List<Teacher> teachers = teacherRepository.findByLocationContainingIgnoreCaseAndIsActiveTrue(location);
        return teachers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Convert Teacher entity to TeacherResponse DTO
    private TeacherResponse mapToResponse(Teacher teacher) {
        // Resolve subject IDs to subject names
        List<String> subjectNames = teacher.getSubjectIds().stream()
                .map(subjectId -> subjectRepository.findById(subjectId)
                        .map(Subject::getName)
                        .orElse("Unknown Subject"))
                .collect(Collectors.toList());

        return TeacherResponse.builder()
                .id(teacher.getId())
                .userId(teacher.getUserId())
                .name(teacher.getName())
                .qualification(teacher.getQualification())
                .experience(teacher.getExperience())
                .subjectNames(subjectNames)
                .bio(teacher.getBio())
                .location(teacher.getLocation())
                .city(teacher.getCity())
                .state(teacher.getState())
                .contactNumber(teacher.getContactNumber())
                .alternateNumber(teacher.getAlternateNumber())
                .isProfileComplete(teacher.isProfileComplete())
                .createdAt(teacher.getCreatedAt())
                .build();
    }
}