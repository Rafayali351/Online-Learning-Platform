package com.learningplatform.service;

import com.learningplatform.dto.DashboardStatsResponse;
import com.learningplatform.dto.UserResponse;
import com.learningplatform.model.Enrollment;
import com.learningplatform.model.Role;
import com.learningplatform.model.User;
import com.learningplatform.repository.CourseRepository;
import com.learningplatform.repository.EnrollmentRepository;
import com.learningplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getBio(), u.getAvatarUrl(), u.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse updateUserRole(Long userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        user.setRole(newRole);
        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getRole(), saved.getBio(), saved.getAvatarUrl(), saved.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getPlatformAnalytics() {
        DashboardStatsResponse stats = new DashboardStatsResponse();
        stats.setTotalCourses(courseRepository.count());
        stats.setTotalStudents(userRepository.countByRole(Role.ROLE_STUDENT));
        stats.setTotalInstructors(userRepository.countByRole(Role.ROLE_INSTRUCTOR));
        stats.setTotalEnrollments(enrollmentRepository.count());
        stats.setTotalCompletions(enrollmentRepository.countByCompletedTrue());

        if (stats.getTotalEnrollments() > 0) {
            double rate = ((double) stats.getTotalCompletions() / stats.getTotalEnrollments()) * 100.0;
            stats.setAverageCompletionRate(Math.round(rate * 10.0) / 10.0);
        } else {
            stats.setAverageCompletionRate(0.0);
        }

        List<Enrollment> allEnrollments = enrollmentRepository.findAll();
        List<DashboardStatsResponse.CourseStudentProgressDto> progressList = new ArrayList<>();
        for (Enrollment e : allEnrollments) {
            DashboardStatsResponse.CourseStudentProgressDto dto = new DashboardStatsResponse.CourseStudentProgressDto();
            dto.setEnrollmentId(e.getId());
            dto.setCourseId(e.getCourse().getId());
            dto.setCourseTitle(e.getCourse().getTitle());
            dto.setStudentId(e.getStudent().getId());
            dto.setStudentName(e.getStudent().getName());
            dto.setStudentEmail(e.getStudent().getEmail());
            dto.setProgressPercentage(e.getProgressPercentage());
            dto.setCompleted(e.isCompleted());
            dto.setEnrolledAt(e.getEnrolledAt().toString());
            dto.setLastAccessedAt(e.getLastAccessedAt() != null ? e.getLastAccessedAt().toString() : e.getEnrolledAt().toString());
            progressList.add(dto);
        }
        stats.setCourseProgressList(progressList);

        return stats;
    }
}
