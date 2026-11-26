package com.learningplatform.dto;

import java.util.List;

public class ProgressUpdateResponse {
    private Long lessonId;
    private Long courseId;
    private boolean completed;
    private int completedLessonsCount;
    private int totalLessonsCount;
    private int progressPercentage;
    private boolean courseCompleted;
    private List<String> newBadgesAwarded;

    public ProgressUpdateResponse() {}

    public Long getLessonId() { return lessonId; }
    public void setLessonId(Long lessonId) { this.lessonId = lessonId; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public int getCompletedLessonsCount() { return completedLessonsCount; }
    public void setCompletedLessonsCount(int completedLessonsCount) { this.completedLessonsCount = completedLessonsCount; }

    public int getTotalLessonsCount() { return totalLessonsCount; }
    public void setTotalLessonsCount(int totalLessonsCount) { this.totalLessonsCount = totalLessonsCount; }

    public int getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; }

    public boolean isCourseCompleted() { return courseCompleted; }
    public void setCourseCompleted(boolean courseCompleted) { this.courseCompleted = courseCompleted; }

    public List<String> getNewBadgesAwarded() { return newBadgesAwarded; }
    public void setNewBadgesAwarded(List<String> newBadgesAwarded) { this.newBadgesAwarded = newBadgesAwarded; }
}
