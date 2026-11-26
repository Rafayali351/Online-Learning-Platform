package com.learningplatform.controller;

import com.learningplatform.dto.EnrollmentResponse;
import com.learningplatform.model.User;
import com.learningplatform.service.AuthService;
import com.learningplatform.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private AuthService authService;

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<EnrollmentResponse>> getMyEnrollments() {
        User student = authService.getCurrentUser();
        return ResponseEntity.ok(enrollmentService.getStudentEnrollments(student));
    }

    @PostMapping("/courses/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentResponse> enrollInCourse(@PathVariable Long courseId) {
        User student = authService.getCurrentUser();
        return ResponseEntity.ok(enrollmentService.enrollStudent(courseId, student));
    }

    @DeleteMapping("/courses/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> unenrollFromCourse(@PathVariable Long courseId) {
        User student = authService.getCurrentUser();
        enrollmentService.unenrollStudent(courseId, student);
        return ResponseEntity.ok().build();
    }
}
