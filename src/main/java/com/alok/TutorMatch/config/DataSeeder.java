// com.alok.TutorMatch.config.DataSeeder.java
package com.alok.TutorMatch.config;

import com.alok.TutorMatch.model.Subject;
import com.alok.TutorMatch.model.User;
import com.alok.TutorMatch.model.enums.SubjectCategory;
import com.alok.TutorMatch.model.enums.UserRole;
import com.alok.TutorMatch.repository.SubjectRepository;
import com.alok.TutorMatch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdminUser();
        seedSubjects();
    }

    private void seedAdminUser() {
        if (!userRepository.existsByEmail("admin@tutormatch.com")) {
            User admin = User.builder()
                    .name("Admin")
                    .email("admin@tutormatch.com")
                    .phone("9999999999")
                    .password(passwordEncoder.encode("admin123"))
                    .role(UserRole.ADMIN)
                    .isActive(true)
                    .build();

            userRepository.save(admin);
            log.info("✅ Admin user created: admin@tutormatch.com / admin123");
        } else {
            log.info("Admin user already exists");
        }
    }

    private void seedSubjects() {
        if (subjectRepository.count() > 0) {
            log.info("Subjects already seeded");
            return;
        }

        List<Subject> subjects = Arrays.asList(
                // SCHOOL SUBJECTS
                createSubject("Mathematics", SubjectCategory.SCHOOL),
                createSubject("Physics", SubjectCategory.SCHOOL),
                createSubject("Chemistry", SubjectCategory.SCHOOL),
                createSubject("Biology", SubjectCategory.SCHOOL),
                createSubject("English", SubjectCategory.SCHOOL),
                createSubject("Hindi", SubjectCategory.SCHOOL),
                createSubject("Sanskrit", SubjectCategory.SCHOOL),
                createSubject("Social Science", SubjectCategory.SCHOOL),
                createSubject("Computer Science", SubjectCategory.SCHOOL),
                createSubject("Environmental Studies", SubjectCategory.SCHOOL),

                // ENGINEERING SUBJECTS
                createSubject("Engineering Mathematics", SubjectCategory.ENGINEERING),
                createSubject("Engineering Physics", SubjectCategory.ENGINEERING),
                createSubject("Engineering Chemistry", SubjectCategory.ENGINEERING),
                createSubject("Basic Electrical Engineering", SubjectCategory.ENGINEERING),
                createSubject("Basic Electronics Engineering", SubjectCategory.ENGINEERING),
                createSubject("Engineering Mechanics", SubjectCategory.ENGINEERING),
                createSubject("Programming in C", SubjectCategory.ENGINEERING),
                createSubject("Data Structures", SubjectCategory.ENGINEERING),
                createSubject("Object Oriented Programming", SubjectCategory.ENGINEERING),
                createSubject("Database Management Systems", SubjectCategory.ENGINEERING),
                createSubject("Operating Systems", SubjectCategory.ENGINEERING),
                createSubject("Computer Networks", SubjectCategory.ENGINEERING),
                createSubject("Software Engineering", SubjectCategory.ENGINEERING),
                createSubject("Web Development", SubjectCategory.ENGINEERING),
                createSubject("Machine Learning", SubjectCategory.ENGINEERING),
                createSubject("Artificial Intelligence", SubjectCategory.ENGINEERING),
                createSubject("Engineering Drawing", SubjectCategory.ENGINEERING),
                createSubject("Thermodynamics", SubjectCategory.ENGINEERING),
                createSubject("Fluid Mechanics", SubjectCategory.ENGINEERING),
                createSubject("Strength of Materials", SubjectCategory.ENGINEERING),

                // MEDICAL SUBJECTS
                createSubject("Anatomy", SubjectCategory.MEDICAL),
                createSubject("Physiology", SubjectCategory.MEDICAL),
                createSubject("Biochemistry", SubjectCategory.MEDICAL),
                createSubject("Pathology", SubjectCategory.MEDICAL),
                createSubject("Pharmacology", SubjectCategory.MEDICAL),
                createSubject("Microbiology", SubjectCategory.MEDICAL),

                // COMMERCE SUBJECTS
                createSubject("Accountancy", SubjectCategory.COMMERCE),
                createSubject("Economics", SubjectCategory.COMMERCE),
                createSubject("Business Studies", SubjectCategory.COMMERCE),
                createSubject("Taxation", SubjectCategory.COMMERCE),
                createSubject("Financial Management", SubjectCategory.COMMERCE),

                // ARTS SUBJECTS
                createSubject("History", SubjectCategory.ARTS),
                createSubject("Geography", SubjectCategory.ARTS),
                createSubject("Political Science", SubjectCategory.ARTS),
                createSubject("Sociology", SubjectCategory.ARTS),
                createSubject("Psychology", SubjectCategory.ARTS),
                createSubject("Fine Arts", SubjectCategory.ARTS),
                createSubject("Literature", SubjectCategory.ARTS),

                // COMPETITIVE EXAMS
                createSubject("JEE Mains", SubjectCategory.COMPETITIVE),
                createSubject("JEE Advanced", SubjectCategory.COMPETITIVE),
                createSubject("NEET UG", SubjectCategory.COMPETITIVE),
                createSubject("UPSC CSE", SubjectCategory.COMPETITIVE),
                createSubject("SSC CGL", SubjectCategory.COMPETITIVE),
                createSubject("Banking Exams", SubjectCategory.COMPETITIVE),
                createSubject("GATE", SubjectCategory.COMPETITIVE),
                createSubject("CAT/MBA", SubjectCategory.COMPETITIVE),

                // PROGRAMMING
                createSubject("Java", SubjectCategory.PROGRAMMING),
                createSubject("Python", SubjectCategory.PROGRAMMING),
                createSubject("JavaScript", SubjectCategory.PROGRAMMING),
                createSubject("React.js", SubjectCategory.PROGRAMMING),
                createSubject("Spring Boot", SubjectCategory.PROGRAMMING),
                createSubject("Android Development", SubjectCategory.PROGRAMMING),
                createSubject("Full Stack Development", SubjectCategory.PROGRAMMING)
        );

        subjectRepository.saveAll(subjects);
        log.info("✅ {} subjects seeded successfully!", subjects.size());
    }

    private Subject createSubject(String name, SubjectCategory category) {
        return Subject.builder()
                .name(name)
                .category(category)
                .isActive(true)
                .build();
    }
}