package com.learningplatform.dto;

import java.util.Map;

public class QuizSubmissionRequest {
    // Map of questionId -> selectedOptionId
    private Map<Long, Long> answers;

    public QuizSubmissionRequest() {}

    public Map<Long, Long> getAnswers() { return answers; }
    public void setAnswers(Map<Long, Long> answers) { this.answers = answers; }
}
