package com.learningplatform.service;

import com.learningplatform.dto.ProgressUpdateResponse;
import com.learningplatform.model.*;
import com.learningplatform.repository.CourseRepository;
import com.learningplatform.repository.EnrollmentRepository;
import com.learningplatform.repository.LessonProgressRepository;
import com.learningplatform.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProgressService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private BadgeService badgeService;

    @Transactional
    public ProgressUpdateResponse toggleLessonCompletion(Long lessonId, User student, boolean completed) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lessonId));

        Course course = lesson.getCourse();

        // Ensure user is enrolled
        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course)
                .orElseGet(() -> {
                    Enrollment newEnr = new Enrollment(student, course);
                    return enrollmentRepository.save(newEnr);
                });

        Optional<LessonProgress> existingProgress = lessonProgressRepository.findByStudentAndLesson(student, lesson);
        if (existingProgress.isPresent()) {
            LessonProgress progress = existingProgress.get();
            progress.setCompleted(completed);
            progress.setCompletedAt(LocalDateTime.now());
            lessonProgressRepository.save(progress);
        } else if (completed) {
            LessonProgress progress = new LessonProgress(student, lesson, course);
            lessonProgressRepository.save(progress);
        }

        long totalLessons = lessonRepository.countByCourse(course);
        long completedLessons = lessonProgressRepository.countByStudentAndCourseAndCompletedTrue(student, course);

        // Core calculation formula: (completed / total) * 100 -> e.g. 4/10 = 40%
        int percentage = totalLessons > 0 ? (int) Math.round(((double) completedLessons / totalLessons) * 100.0) : 0;
        if (percentage > 100) percentage = 100;

        enrollment.setProgressPercentage(percentage);
        enrollment.setLastAccessedAt(LocalDateTime.now());

        boolean isFinished = percentage >= 100;
        enrollment.setCompleted(isFinished);
        if (isFinished && enrollment.getCompletedAt() == null) {
            enrollment.setCompletedAt(LocalDateTime.now());
        } else if (!isFinished) {
            enrollment.setCompletedAt(null);
        }
        enrollmentRepository.save(enrollment);

        List<String> newBadges = new ArrayList<>();
        if (completedLessons >= 1) {
            badgeService.checkAndAwardBadge(student, "FIRST_LESSON").ifPresent(newBadges::add);
        }
        if (percentage >= 50) {
            badgeService.checkAndAwardBadge(student, "HALF_WAY").ifPresent(newBadges::add);
        }
        if (isFinished) {
            badgeService.checkAndAwardBadge(student, "COURSE_COMPLETED").ifPresent(newBadges::add);
        }

        ProgressUpdateResponse response = new ProgressUpdateResponse();
        response.setLessonId(lessonId);
        response.setCourseId(course.getId());
        response.setCompleted(completed);
        response.setCompletedLessonsCount((int) completedLessons);
        response.setTotalLessonsCount((int) totalLessons);
        response.setProgressPercentage(percentage);
        response.setCourseCompleted(isFinished);
        response.setNewBadgesAwarded(newBadges);

        return response;
    }
}
