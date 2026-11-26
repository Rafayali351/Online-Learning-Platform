package com.learningplatform.controller;

import com.learningplatform.dto.CourseRequest;
import com.learningplatform.dto.CourseResponse;
import com.learningplatform.dto.LessonRequest;
import com.learningplatform.dto.LessonResponse;
import com.learningplatform.model.User;
import com.learningplatform.service.AuthService;
import com.learningplatform.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllPublishedCourses() {
        return ResponseEntity.ok(courseService.getAllPublishedCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseDetails(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseRequest request) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(courseService.createCourse(request, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseResponse> updateCourse(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(courseService.updateCourse(id, request, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        courseService.deleteCourse(id, user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{courseId}/lessons")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<LessonResponse> addLesson(@PathVariable Long courseId, @Valid @RequestBody LessonRequest request) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(courseService.addLesson(courseId, request, user));
    }

    @PutMapping("/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<LessonResponse> updateLesson(@PathVariable Long lessonId, @Valid @RequestBody LessonRequest request) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(courseService.updateLesson(lessonId, request, user));
    }

    @DeleteMapping("/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> deleteLesson(@PathVariable Long lessonId) {
        User user = authService.getCurrentUser();
        courseService.deleteLesson(lessonId, user);
        return ResponseEntity.ok().build();
    }
}
