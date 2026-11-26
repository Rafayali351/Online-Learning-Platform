package com.learningplatform.dto;

import java.util.List;

public class QuizDto {
    private Long id;
    private Long courseId;
    private String title;
    private String description;
    private int passingScore;
    private List<QuestionDto> questions;

    public QuizDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPassingScore() { return passingScore; }
    public void setPassingScore(int passingScore) { this.passingScore = passingScore; }

    public List<QuestionDto> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDto> questions) { this.questions = questions; }

    public static class QuestionDto {
        private Long id;
        private String questionText;
        private int orderIndex;
        private String explanation;
        private List<OptionDto> options;

        public QuestionDto() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getQuestionText() { return questionText; }
        public void setQuestionText(String questionText) { this.questionText = questionText; }

        public int getOrderIndex() { return orderIndex; }
        public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }

        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }

        public List<OptionDto> getOptions() { return options; }
        public void setOptions(List<OptionDto> options) { this.options = options; }
    }

    public static class OptionDto {
        private Long id;
        private String optionText;
        private Boolean isCorrect; // null when sent to students taking the quiz

        public OptionDto() {}
        public OptionDto(Long id, String optionText, Boolean isCorrect) {
            this.id = id;
            this.optionText = optionText;
            this.isCorrect = isCorrect;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getOptionText() { return optionText; }
        public void setOptionText(String optionText) { this.optionText = optionText; }

        public Boolean getIsCorrect() { return isCorrect; }
        public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    }
}
