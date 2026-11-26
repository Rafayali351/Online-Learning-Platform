package com.learningplatform.dto;

import java.util.List;

public class DashboardStatsResponse {
    private long totalCourses;
    private long totalStudents;
    private long totalInstructors;
    private long totalEnrollments;
    private long totalCompletions;
    private double averageCompletionRate;
    private List<CourseStudentProgressDto> courseProgressList;

    public DashboardStatsResponse() {}

    public long getTotalCourses() { return totalCourses; }
    public void setTotalCourses(long totalCourses) { this.totalCourses = totalCourses; }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getTotalInstructors() { return totalInstructors; }
    public void setTotalInstructors(long totalInstructors) { this.totalInstructors = totalInstructors; }

    public long getTotalEnrollments() { return totalEnrollments; }
    public void setTotalEnrollments(long totalEnrollments) { this.totalEnrollments = totalEnrollments; }

    public long getTotalCompletions() { return totalCompletions; }
    public void setTotalCompletions(long totalCompletions) { this.totalCompletions = totalCompletions; }

    public double getAverageCompletionRate() { return averageCompletionRate; }
    public void setAverageCompletionRate(double averageCompletionRate) { this.averageCompletionRate = averageCompletionRate; }

    public List<CourseStudentProgressDto> getCourseProgressList() { return courseProgressList; }
    public void setCourseProgressList(List<CourseStudentProgressDto> courseProgressList) { this.courseProgressList = courseProgressList; }

    public static class CourseStudentProgressDto {
        private Long enrollmentId;
        private Long courseId;
        private String courseTitle;
        private Long studentId;
        private String studentName;
        private String studentEmail;
        private int progressPercentage;
        private boolean completed;
        private String enrolledAt;
        private String lastAccessedAt;

        public CourseStudentProgressDto() {}

        public Long getEnrollmentId() { return enrollmentId; }
        public void setEnrollmentId(Long enrollmentId) { this.enrollmentId = enrollmentId; }

        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }

        public String getCourseTitle() { return courseTitle; }
        public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }

        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }

        public String getStudentEmail() { return studentEmail; }
        public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

        public int getProgressPercentage() { return progressPercentage; }
        public void setProgressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; }

        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }

        public String getEnrolledAt() { return enrolledAt; }
        public void setEnrolledAt(String enrolledAt) { this.enrolledAt = enrolledAt; }

        public String getLastAccessedAt() { return lastAccessedAt; }
        public void setLastAccessedAt(String lastAccessedAt) { this.lastAccessedAt = lastAccessedAt; }
    }
}
