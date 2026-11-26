package com.learningplatform.service;

import com.learningplatform.dto.EnrollmentResponse;
import com.learningplatform.model.Course;
import com.learningplatform.model.Enrollment;
import com.learningplatform.model.User;
import com.learningplatform.repository.CourseRepository;
import com.learningplatform.repository.EnrollmentRepository;
import com.learningplatform.repository.LessonProgressRepository;
import com.learningplatform.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private BadgeService badgeService;

    @Transactional
    public EnrollmentResponse enrollStudent(Long courseId, User student) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));

        Optional<Enrollment> existing = enrollmentRepository.findByStudentAndCourse(student, course);
        if (existing.isPresent()) {
            return mapToResponse(existing.get());
        }

        Enrollment enrollment = new Enrollment(student, course);
        Enrollment saved = enrollmentRepository.save(enrollment);

        // Award FIRST_ENROLLMENT badge if applicable
        badgeService.checkAndAwardBadge(student, "FIRST_ENROLLMENT");

        return mapToResponse(saved);
    }

    @Transactional
    public void unenrollStudent(Long courseId, User student) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));

        Optional<Enrollment> existing = enrollmentRepository.findByStudentAndCourse(student, course);
        if (existing.isPresent()) {
            lessonProgressRepository.deleteByStudentAndCourse(student, course);
            enrollmentRepository.delete(existing.get());
        }
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getStudentEnrollments(User student) {
        List<Enrollment> list = enrollmentRepository.findByStudentOrderByLastAccessedAtDesc(student);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getCourseEnrollments(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));
        List<Enrollment> list = enrollmentRepository.findByCourse(course);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public EnrollmentResponse mapToResponse(Enrollment enrollment) {
        EnrollmentResponse res = new EnrollmentResponse();
        res.setId(enrollment.getId());
        res.setCourseId(enrollment.getCourse().getId());
        res.setCourseTitle(enrollment.getCourse().getTitle());
        res.setCourseCategory(enrollment.getCourse().getCategory());
        res.setCourseLevel(enrollment.getCourse().getLevel());
        res.setCourseThumbnailUrl(enrollment.getCourse().getThumbnailUrl());
        if (enrollment.getCourse().getInstructor() != null) {
            res.setInstructorName(enrollment.getCourse().getInstructor().getName());
        }
        res.setStudentId(enrollment.getStudent().getId());
        res.setStudentName(enrollment.getStudent().getName());
        res.setEnrolledAt(enrollment.getEnrolledAt());
        res.setLastAccessedAt(enrollment.getLastAccessedAt());
        res.setProgressPercentage(enrollment.getProgressPercentage());
        res.setCompleted(enrollment.isCompleted());
        res.setCompletedAt(enrollment.getCompletedAt());

        long total = lessonRepository.countByCourse(enrollment.getCourse());
        long completed = lessonProgressRepository.countByStudentAndCourseAndCompletedTrue(enrollment.getStudent(), enrollment.getCourse());
        res.setTotalLessons((int) total);
        res.setCompletedLessons((int) completed);

        return res;
    }
}
