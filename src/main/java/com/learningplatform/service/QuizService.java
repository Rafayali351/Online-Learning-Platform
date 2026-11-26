package com.learningplatform.service;

import com.learningplatform.dto.QuizDto;
import com.learningplatform.dto.QuizResultResponse;
import com.learningplatform.dto.QuizSubmissionRequest;
import com.learningplatform.model.*;
import com.learningplatform.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizSubmissionRepository submissionRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private BadgeService badgeService;

    @Transactional(readOnly = true)
    public List<QuizDto> getQuizzesForCourse(Long courseId, boolean isInstructorOrAdmin) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));

        List<Quiz> quizzes = quizRepository.findByCourse(course);
        return quizzes.stream().map(q -> mapToQuizDto(q, isInstructorOrAdmin)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public QuizDto getQuizById(Long quizId, boolean isInstructorOrAdmin) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found: " + quizId));
        return mapToQuizDto(quiz, isInstructorOrAdmin);
    }

    @Transactional
    public QuizDto createQuiz(Long courseId, QuizDto dto, User instructor) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));

        if (!instructor.getRole().equals(Role.ROLE_ADMIN) && !course.getInstructor().getId().equals(instructor.getId())) {
            throw new RuntimeException("Access denied");
        }

        Quiz quiz = new Quiz(course, dto.getTitle(), dto.getDescription(), dto.getPassingScore() > 0 ? dto.getPassingScore() : 70);

        if (dto.getQuestions() != null) {
            for (QuizDto.QuestionDto qDto : dto.getQuestions()) {
                QuizQuestion question = new QuizQuestion(quiz, qDto.getQuestionText(), qDto.getOrderIndex(), qDto.getExplanation());
                if (qDto.getOptions() != null) {
                    for (QuizDto.OptionDto optDto : qDto.getOptions()) {
                        QuizOption opt = new QuizOption(question, optDto.getOptionText(), Boolean.TRUE.equals(optDto.getIsCorrect()));
                        question.getOptions().add(opt);
                    }
                }
                quiz.getQuestions().add(question);
            }
        }

        Quiz saved = quizRepository.save(quiz);
        return mapToQuizDto(saved, true);
    }

    @Transactional
    public QuizResultResponse submitQuiz(Long quizId, QuizSubmissionRequest request, User student) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found: " + quizId));

        List<QuizQuestion> questions = quiz.getQuestions();
        int total = questions.size();
        int correct = 0;
        Map<Long, Long> correctMap = new HashMap<>();
        Map<Long, String> explanationMap = new HashMap<>();

        Map<Long, Long> studentAnswers = request.getAnswers() != null ? request.getAnswers() : Collections.emptyMap();

        for (QuizQuestion q : questions) {
            explanationMap.put(q.getId(), q.getExplanation());
            Long correctOptId = null;
            for (QuizOption opt : q.getOptions()) {
                if (opt.isCorrect()) {
                    correctOptId = opt.getId();
                    correctMap.put(q.getId(), opt.getId());
                    break;
                }
            }

            Long chosenOptId = studentAnswers.get(q.getId());
            if (chosenOptId != null && correctOptId != null && chosenOptId.equals(correctOptId)) {
                correct++;
            }
        }

        int score = total > 0 ? (int) Math.round(((double) correct / total) * 100.0) : 0;
        boolean passed = score >= quiz.getPassingScore();

        QuizSubmission submission = new QuizSubmission(student, quiz, score, correct, total, passed);
        QuizSubmission saved = submissionRepository.save(submission);

        List<String> badges = new ArrayList<>();
        if (passed) {
            badgeService.checkAndAwardBadge(student, "QUIZ_PASSED").ifPresent(badges::add);
        }
        if (score == 100) {
            badgeService.checkAndAwardBadge(student, "QUIZ_MASTER").ifPresent(badges::add);
        }

        QuizResultResponse res = new QuizResultResponse();
        res.setSubmissionId(saved.getId());
        res.setQuizId(quiz.getId());
        res.setQuizTitle(quiz.getTitle());
        res.setScore(score);
        res.setCorrectAnswers(correct);
        res.setTotalQuestions(total);
        res.setPassed(passed);
        res.setPassingScore(quiz.getPassingScore());
        res.setSubmittedAt(saved.getSubmittedAt());
        res.setCorrectOptionMap(correctMap);
        res.setExplanations(explanationMap);
        res.setNewBadgesAwarded(badges);

        return res;
    }

    public QuizDto mapToQuizDto(Quiz quiz, boolean includeAnswers) {
        QuizDto dto = new QuizDto();
        dto.setId(quiz.getId());
        dto.setCourseId(quiz.getCourse().getId());
        dto.setTitle(quiz.getTitle());
        dto.setDescription(quiz.getDescription());
        dto.setPassingScore(quiz.getPassingScore());

        List<QuizDto.QuestionDto> qDtos = new ArrayList<>();
        if (quiz.getQuestions() != null) {
            for (QuizQuestion q : quiz.getQuestions()) {
                QuizDto.QuestionDto qDto = new QuizDto.QuestionDto();
                qDto.setId(q.getId());
                qDto.setQuestionText(q.getQuestionText());
                qDto.setOrderIndex(q.getOrderIndex());
                if (includeAnswers) {
                    qDto.setExplanation(q.getExplanation());
                }

                List<QuizDto.OptionDto> optDtos = new ArrayList<>();
                if (q.getOptions() != null) {
                    for (QuizOption opt : q.getOptions()) {
                        QuizDto.OptionDto oDto = new QuizDto.OptionDto();
                        oDto.setId(opt.getId());
                        oDto.setOptionText(opt.getOptionText());
                        if (includeAnswers) {
                            oDto.setIsCorrect(opt.isCorrect());
                        }
                        optDtos.add(oDto);
                    }
                }
                qDto.setOptions(optDtos);
                qDtos.add(qDto);
            }
        }
        dto.setQuestions(qDtos);
        return dto;
    }
}
