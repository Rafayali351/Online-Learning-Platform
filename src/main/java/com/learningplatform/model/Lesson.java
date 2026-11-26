package com.learningplatform.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "lessons")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    @JsonIgnoreProperties({"lessons", "quizzes"})
    private Course course;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Column(nullable = false)
    private String contentType; // "VIDEO", "TEXT", "QUIZ"

    private String videoUrl; // Embedded/recorded video (YouTube, MP4, etc.)

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String content; // Rich text / markdown / code snippets

    private int durationMinutes = 15;

    @Column(nullable = false)
    private int orderIndex = 1;

    private boolean isFreePreview = false;

    public Lesson() {}

    public Lesson(Course course, String title, String description, String contentType, String videoUrl, String content, int durationMinutes, int orderIndex) {
        this.course = course;
        this.title = title;
        this.description = description;
        this.contentType = contentType;
        this.videoUrl = videoUrl;
        this.content = content;
        this.durationMinutes = durationMinutes;
        this.orderIndex = orderIndex;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }

    public boolean isFreePreview() { return isFreePreview; }
    public void setFreePreview(boolean freePreview) { isFreePreview = freePreview; }
}
