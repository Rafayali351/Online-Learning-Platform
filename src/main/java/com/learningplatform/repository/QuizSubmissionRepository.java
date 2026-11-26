package com.learningplatform.repository;

import com.learningplatform.model.Quiz;
import com.learningplatform.model.QuizSubmission;
import com.learningplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findByStudent(User student);
    List<QuizSubmission> findByQuiz(Quiz quiz);
    List<QuizSubmission> findByStudentAndQuizOrderBySubmittedAtDesc(User student, Quiz quiz);
    Optional<QuizSubmission> findFirstByStudentAndQuizOrderByScoreDesc(User student, Quiz quiz);
}
