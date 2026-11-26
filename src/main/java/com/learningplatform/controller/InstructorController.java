package com.learningplatform.controller;

import com.learningplatform.dto.CourseResponse;
import com.learningplatform.dto.EnrollmentResponse;
import com.learningplatform.model.User;
import com.learningplatform.service.AuthService;
import com.learningplatform.service.CourseService;
import com.learningplatform.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/instructor")
@PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
public class InstructorController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private AuthService authService;

    @GetMapping("/courses")
    public ResponseEntity<List<CourseResponse>> getInstructorCourses() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(courseService.getCoursesByInstructor(user));
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<List<EnrollmentResponse>> getCourseStudents(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getCourseEnrollments(courseId));
    }
}
