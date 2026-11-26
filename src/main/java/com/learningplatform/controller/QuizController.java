package com.learningplatform.controller;

import com.learningplatform.dto.QuizDto;
import com.learningplatform.dto.QuizResultResponse;
import com.learningplatform.dto.QuizSubmissionRequest;
import com.learningplatform.model.Role;
import com.learningplatform.model.User;
import com.learningplatform.service.AuthService;
import com.learningplatform.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private AuthService authService;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<QuizDto>> getQuizzesForCourse(@PathVariable Long courseId) {
        User user = authService.getCurrentUser();
        boolean isInstructorOrAdmin = user != null &&
                (user.getRole().equals(Role.ROLE_INSTRUCTOR) || user.getRole().equals(Role.ROLE_ADMIN));
        return ResponseEntity.ok(quizService.getQuizzesForCourse(courseId, isInstructorOrAdmin));
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizDto> getQuizById(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        boolean isInstructorOrAdmin = user != null &&
                (user.getRole().equals(Role.ROLE_INSTRUCTOR) || user.getRole().equals(Role.ROLE_ADMIN));
        return ResponseEntity.ok(quizService.getQuizById(id, isInstructorOrAdmin));
    }

    @PostMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<QuizDto> createQuiz(@PathVariable Long courseId, @RequestBody QuizDto quizDto) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(quizService.createQuiz(courseId, quizDto, user));
    }

    @PostMapping("/{quizId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<QuizResultResponse> submitQuiz(@PathVariable Long quizId, @RequestBody QuizSubmissionRequest request) {
        User student = authService.getCurrentUser();
        return ResponseEntity.ok(quizService.submitQuiz(quizId, request, student));
    }
}
