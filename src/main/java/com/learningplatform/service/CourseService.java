package com.learningplatform.service;

import com.learningplatform.dto.CourseRequest;
import com.learningplatform.dto.CourseResponse;
import com.learningplatform.dto.LessonRequest;
import com.learningplatform.dto.LessonResponse;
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
import java.util.stream.Collectors;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private AuthService authService;

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllPublishedCourses() {
        User currentUser = authService.getCurrentUser();
        List<Course> courses = courseRepository.findByPublishedTrue();
        return courses.stream().map(c -> mapToCourseResponse(c, currentUser, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByInstructor(User instructor) {
        List<Course> courses = courseRepository.findByInstructor(instructor);
        return courses.stream().map(c -> mapToCourseResponse(c, instructor, true)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCoursesAdmin() {
        List<Course> courses = courseRepository.findAll();
        User currentUser = authService.getCurrentUser();
        return courses.stream().map(c -> mapToCourseResponse(c, currentUser, true)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseDetails(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
        User currentUser = authService.getCurrentUser();
        return mapToCourseResponse(course, currentUser, true);
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request, User instructor) {
        Course course = new Course(
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getLevel(),
                request.getThumbnailUrl(),
                instructor
        );
        course.setPublished(request.isPublished());
        Course saved = courseRepository.save(course);
        return mapToCourseResponse(saved, instructor, true);
    }

    @Transactional
    public CourseResponse updateCourse(Long courseId, CourseRequest request, User user) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        if (!user.getRole().equals(Role.ROLE_ADMIN) && !course.getInstructor().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied: You can only edit your own courses.");
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        course.setLevel(request.getLevel());
        if (request.getThumbnailUrl() != null) {
            course.setThumbnailUrl(request.getThumbnailUrl());
        }
        course.setPublished(request.isPublished());
        course.setUpdatedAt(LocalDateTime.now());

        Course saved = courseRepository.save(course);
        return mapToCourseResponse(saved, user, true);
    }

    @Transactional
    public void deleteCourse(Long courseId, User user) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        if (!user.getRole().equals(Role.ROLE_ADMIN) && !course.getInstructor().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied: You can only delete your own courses.");
        }

        courseRepository.delete(course);
    }

    @Transactional
    public LessonResponse addLesson(Long courseId, LessonRequest request, User user) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        if (!user.getRole().equals(Role.ROLE_ADMIN) && !course.getInstructor().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied: You can only add lessons to your own courses.");
        }

        int nextOrder = request.getOrderIndex();
        if (nextOrder <= 0) {
            nextOrder = (int) lessonRepository.countByCourse(course) + 1;
        }

        Lesson lesson = new Lesson(
                course,
                request.getTitle(),
                request.getDescription(),
                request.getContentType(),
                request.getVideoUrl(),
                request.getContent(),
                request.getDurationMinutes(),
                nextOrder
        );
        lesson.setFreePreview(request.isFreePreview());

        Lesson saved = lessonRepository.save(lesson);
        return mapToLessonResponse(saved, false);
    }

    @Transactional
    public LessonResponse updateLesson(Long lessonId, LessonRequest request, User user) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lessonId));

        Course course = lesson.getCourse();
        if (!user.getRole().equals(Role.ROLE_ADMIN) && !course.getInstructor().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        lesson.setTitle(request.getTitle());
        lesson.setDescription(request.getDescription());
        lesson.setContentType(request.getContentType());
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setContent(request.getContent());
        lesson.setDurationMinutes(request.getDurationMinutes());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setFreePreview(request.isFreePreview());

        Lesson saved = lessonRepository.save(lesson);
        return mapToLessonResponse(saved, false);
    }

    @Transactional
    public void deleteLesson(Long lessonId, User user) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lessonId));

        Course course = lesson.getCourse();
        if (!user.getRole().equals(Role.ROLE_ADMIN) && !course.getInstructor().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        lessonRepository.delete(lesson);
    }

    public CourseResponse mapToCourseResponse(Course course, User currentUser, boolean includeLessons) {
        CourseResponse res = new CourseResponse();
        res.setId(course.getId());
        res.setTitle(course.getTitle());
        res.setDescription(course.getDescription());
        res.setCategory(course.getCategory());
        res.setLevel(course.getLevel());
        res.setThumbnailUrl(course.getThumbnailUrl());
        res.setPublished(course.isPublished());
        res.setCreatedAt(course.getCreatedAt());

        if (course.getInstructor() != null) {
            res.setInstructorId(course.getInstructor().getId());
            res.setInstructorName(course.getInstructor().getName());
        }

        List<Lesson> lessons = lessonRepository.findByCourseOrderByOrderIndexAsc(course);
        res.setLessonCount(lessons.size());
        int totalMinutes = lessons.stream().mapToInt(Lesson::getDurationMinutes).sum();
        res.setTotalDurationMinutes(totalMinutes);

        long enrollmentsCount = enrollmentRepository.countByCourse(course);
        res.setStudentCount(enrollmentsCount);

        if (currentUser != null && currentUser.getRole().equals(Role.ROLE_STUDENT)) {
            Optional<Enrollment> enrollmentOpt = enrollmentRepository.findByStudentAndCourse(currentUser, course);
            if (enrollmentOpt.isPresent()) {
                res.setEnrolled(true);
                res.setProgressPercentage(enrollmentOpt.get().getProgressPercentage());
                long completed = lessonProgressRepository.countByStudentAndCourseAndCompletedTrue(currentUser, course);
                res.setCompletedLessonsCount((int) completed);
            } else {
                res.setEnrolled(false);
            }
        }

        if (includeLessons) {
            List<LessonResponse> lessonResponses = new ArrayList<>();
            for (Lesson l : lessons) {
                boolean completed = false;
                if (currentUser != null) {
                    completed = lessonProgressRepository.existsByStudentAndLessonAndCompletedTrue(currentUser, l);
                }
                lessonResponses.add(mapToLessonResponse(l, completed));
            }
            res.setLessons(lessonResponses);
        }

        return res;
    }

    public LessonResponse mapToLessonResponse(Lesson lesson, boolean completed) {
        LessonResponse res = new LessonResponse();
        res.setId(lesson.getId());
        res.setCourseId(lesson.getCourse().getId());
        res.setTitle(lesson.getTitle());
        res.setDescription(lesson.getDescription());
        res.setContentType(lesson.getContentType());
        res.setVideoUrl(lesson.getVideoUrl());
        res.setContent(lesson.getContent());
        res.setDurationMinutes(lesson.getDurationMinutes());
        res.setOrderIndex(lesson.getOrderIndex());
        res.setFreePreview(lesson.isFreePreview());
        res.setCompleted(completed);
        return res;
    }
}
