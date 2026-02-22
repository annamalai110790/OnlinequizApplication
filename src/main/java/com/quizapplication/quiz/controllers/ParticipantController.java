package com.quizapplication.quiz.controllers;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.dto.QuizResultResponseDTO;
import com.quizapplication.quiz.dto.QuizSubmissionDTO;
import com.quizapplication.quiz.entity.Attempt;
import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.services.AttemptService;
import com.quizapplication.quiz.services.QuizService;
import com.quizapplication.quiz.services.UserService;

@RestController
@RequestMapping("/api/participant")
@CrossOrigin(origins = "*")
public class ParticipantController {

    @Autowired
    private QuizService quizService;
    @Autowired
    private AttemptService attemptService;

    @Autowired
    private UserService userService;

    // To get all quizzes for a participant
    @GetMapping("/quizzes")
    public ResponseEntity<List<QuizDTO>> getAllQuizzes(@RequestParam Long userId) {
        User user = userService.getUserById(userId);
        List<QuizDTO> quizzes = quizService.getAllQuizzes(user.getRole());
        return ResponseEntity.ok(quizzes);
    }

    // To get a specific quiz for a participant
    @GetMapping("/quiz/{quizId}/user/{userId}")
    public ResponseEntity<QuizDTO> getQuiz(
            @PathVariable Long quizId,
            @PathVariable Long userId) {

        return ResponseEntity.ok(quizService.getQuizWithQuestions(quizId, userId));
    }

    // To get all attempts for a participant
    @GetMapping("/attempts/{userId}")
    public ResponseEntity<List<Attempt>> getUserAttempts(@PathVariable Long userId) {
        return ResponseEntity.ok(attemptService.getAttemptsByUser(userId));
    }

    // To submit a quiz
    @PostMapping("/submit")
    public ResponseEntity<QuizResultResponseDTO> submitQuiz(@RequestBody QuizSubmissionDTO dto) {
        System.out.println("Received DTO: " + dto); // Debug log
        QuizResultResponseDTO result = quizService.submitQuiz(dto);
        return ResponseEntity.ok(result);
    }

    // Start Quiz REST endpoint
    @GetMapping("/startQuiz/{quizId}/user/{userId}")
    public ResponseEntity<Map<String, Object>> startQuiz(
            @PathVariable Long quizId,
            @PathVariable Long userId) {

        // Get Quiz
        Quiz quiz = quizService.getQuizById(quizId);

        // Create new Attempt
        Attempt attempt = Attempt.builder()
                .userId(userId)
                .quizId(quizId)
                .startedAt(Instant.now())
                .timeLimit(quiz.getTimeLimit())
                .build();

        attempt = attemptService.saveAttempt(attempt);

        // Prepare JSON response
        Map<String, Object> response = new HashMap<>();
        response.put("quiz", quizService.getQuizWithQuestions(quizId, userId));

        return ResponseEntity.ok(response);
    }

}
