package com.example.enrollmentservice;

import java.util.List;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.enrollmentservice.StudentResponseDTO;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final RestTemplate restTemplate;
    private final CourseClient courseClient;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            RestTemplate restTemplate,
            CourseClient courseClient) {

        this.enrollmentRepository = enrollmentRepository;
        this.restTemplate = restTemplate;
        this.courseClient = courseClient;
    }

    // GET - Get all enrollments
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    // GET - Get enrollment by ID
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Enrollment not found with ID: " + id));
    }

 // POST - Create enrollment

    @CircuitBreaker(
            name = "courseServiceCircuitBreaker",
            fallbackMethod = "courseServiceFallback"
    )
    @Retry(name = "courseServiceRetry")
    public Enrollment addEnrollment(Enrollment enrollment) {

        // Call Student Service using RestTemplate
        StudentResponseDTO student = restTemplate.getForObject(
                "http://localhost:8081/students/" + enrollment.getStudentId(),
                StudentResponseDTO.class
        );

        if (student == null) {
            throw new RuntimeException("Student not found");
        }

        // Call Course Service using OpenFeign
        CourseResponseDTO course = courseClient.getCourseById(
                enrollment.getCourseId()
        );

        if (course == null) {
            throw new RuntimeException("Course not found");
        }

        // Save enrollment if both student and course exist
        return enrollmentRepository.save(enrollment);
    }


    // FALLBACK METHOD
    public Enrollment courseServiceFallback(
            Enrollment enrollment, Throwable exception) {

        throw new CourseServiceUnavailableException(
                "Course Service is temporarily unavailable. Please try again later."
        );
    }

    // PUT - Update enrollment
    public Enrollment updateEnrollment(Long id, Enrollment enrollment) {

        Enrollment existingEnrollment = enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Enrollment not found with ID: " + id));

        existingEnrollment.setStudentId(enrollment.getStudentId());
        existingEnrollment.setCourseId(enrollment.getCourseId());

        return enrollmentRepository.save(existingEnrollment);
    }

    // DELETE - Delete enrollment
    public void deleteEnrollment(Long id) {

        if (!enrollmentRepository.existsById(id)) {
            throw new RuntimeException("Enrollment not found with ID: " + id);
        }

        enrollmentRepository.deleteById(id);
    }
}