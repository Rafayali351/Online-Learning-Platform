package com.learningplatform.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class QuizResultResponse {
    private Long submissionId;
    private Long quizId;
    private String quizTitle;
    private int score;
    private int correctAnswers;
    private int totalQuestions;
    private boolean passed;
    private int passingScore;
    private LocalDateTime submittedAt;
    private Map<Long, Long> correctOptionMap; // questionId -> correctOptionId
    private Map<Long, String> explanations; // questionId -> explanation
    private List<String> newBadgesAwarded;

    public QuizResultResponse() {}

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }

    public String getQuizTitle() { return quizTitle; }
    public void setQuizTitle(String quizTitle) { this.quizTitle = quizTitle; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }

    public int getPassingScore() { return passingScore; }
    public void setPassingScore(int passingScore) { this.passingScore = passingScore; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public Map<Long, Long> getCorrectOptionMap() { return correctOptionMap; }
    public void setCorrectOptionMap(Map<Long, Long> correctOptionMap) { this.correctOptionMap = correctOptionMap; }

    public Map<Long, String> getExplanations() { return explanations; }
    public void setExplanations(Map<Long, String> explanations) { this.explanations = explanations; }

    public List<String> getNewBadgesAwarded() { return newBadgesAwarded; }
    public void setNewBadgesAwarded(List<String> newBadgesAwarded) { this.newBadgesAwarded = newBadgesAwarded; }
}
