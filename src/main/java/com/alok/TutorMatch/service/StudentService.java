package com.alok.TutorMatch.service;


import com.alok.TutorMatch.dto.request.StudentProfileRequest;
import com.alok.TutorMatch.dto.response.StudentResponse;
import com.alok.TutorMatch.exception.ResourceNotFoundException;
import com.alok.TutorMatch.model.Student;
import com.alok.TutorMatch.model.Subject;
import com.alok.TutorMatch.repository.StudentRepository;
import com.alok.TutorMatch.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    // Create or Update Student Profile
    public StudentResponse createOrUpdateProfile(String userId, StudentProfileRequest request) {
        log.info("Creating/Updating student profile for userId: {}", userId);

        // Check if profile already exists
        Student student = studentRepository.findByUserId(userId)
                .orElse(Student.builder().userId(userId).build());

        // Update fields
        student.setName(request.getName());
        student.setStudentClass(request.getStudentClass());
        student.setSubjectIds(request.getSubjectIds());
        student.setAddress(request.getAddress());
        student.setCity(request.getCity());
        student.setState(request.getState());
        student.setPincode(request.getPincode());
        student.setContactNumber(request.getContactNumber());
        student.setAlternateNumber(request.getAlternateNumber());
        student.setProfileComplete(true);
        student.setUpdatedAt(LocalDateTime.now());

        Student savedStudent = studentRepository.save(student);
        log.info("Student profile saved: {}", savedStudent.getId());

        return mapToResponse(savedStudent);
    }

    // Get own profile
    public StudentResponse getProfile(String userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found. Please create your profile first."));

        return mapToResponse(student);
    }

    // Get student by ID (for teachers to view basic info)
    public StudentResponse getStudentById(String studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        return mapToResponse(student);
    }

    // Get all active students (for teachers to browse)
    public List<StudentResponse> getAllActiveStudents() {
        List<Student> students = studentRepository.findByIsActiveTrue();
        return students.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Search students by city
    public List<StudentResponse> searchByCity(String city) {
        List<Student> students = studentRepository.findByCityAndIsActiveTrue(city);
        return students.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Search students by class
    public List<StudentResponse> searchByClass(String studentClass) {
        List<Student> students = studentRepository.findByStudentClassContainingIgnoreCaseAndIsActiveTrue(studentClass);
        return students.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Convert Student entity to StudentResponse DTO
    private StudentResponse mapToResponse(Student student) {
        // Resolve subject IDs to subject names
        List<String> subjectNames = student.getSubjectIds().stream()
                .map(subjectId -> subjectRepository.findById(subjectId)
                        .map(Subject::getName)
                        .orElse("Unknown Subject"))
                .collect(Collectors.toList());

        return StudentResponse.builder()
                .id(student.getId())
                .userId(student.getUserId())
                .name(student.getName())
                .studentClass(student.getStudentClass())
                .subjectNames(subjectNames)
                .address(student.getAddress())
                .city(student.getCity())
                .state(student.getState())
                .pincode(student.getPincode())
                .contactNumber(student.getContactNumber())
                .alternateNumber(student.getAlternateNumber())
                .isProfileComplete(student.isProfileComplete())
                .createdAt(student.getCreatedAt())
                .build();
    }
}