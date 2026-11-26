package com.learningplatform.controller;

import com.learningplatform.dto.ProgressUpdateResponse;
import com.learningplatform.model.User;
import com.learningplatform.service.AuthService;
import com.learningplatform.service.ProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private AuthService authService;

    @PostMapping("/lessons/{lessonId}/toggle")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ProgressUpdateResponse> toggleLesson(
            @PathVariable Long lessonId,
            @RequestBody(required = false) Map<String, Boolean> body) {
        User student = authService.getCurrentUser();
        boolean completed = body == null || body.getOrDefault("completed", true);
        return ResponseEntity.ok(progressService.toggleLessonCompletion(lessonId, student, completed));
    }
}
