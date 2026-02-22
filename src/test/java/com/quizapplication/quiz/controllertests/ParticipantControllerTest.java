package com.quizapplication.quiz.controllertests;

import com.quizapplication.quiz.controllers.ParticipantController;
import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.dto.QuizResultResponseDTO;
import com.quizapplication.quiz.dto.QuizSubmissionDTO;
import com.quizapplication.quiz.entity.Attempt;
import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.entity.Role;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.services.AttemptService;
import com.quizapplication.quiz.services.QuizService;
import com.quizapplication.quiz.services.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ParticipantControllerTest {

    @Mock
    private QuizService quizService;

    @Mock
    private AttemptService attemptService;

    @Mock
    private UserService userService;

    @InjectMocks
    private ParticipantController participantController;

    private User user;
    private Quiz quiz;
    private QuizDTO quizDTO;
    private Attempt attempt;
    private QuizSubmissionDTO quizSubmissionDTO;
    private QuizResultResponseDTO quizResultResponseDTO;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setRole(Role.PARTICIPANT);

        quiz = new Quiz();
        quiz.setId(1L);
        quiz.setTitle("Java Basics Quiz");
        quiz.setTimeLimit(30); // 30 mins

        quizDTO = new QuizDTO();
        quizDTO.setId(1L);
        quizDTO.setTitle("Java Basics Quiz");

        attempt = Attempt.builder()
                .userId(1L)
                .quizId(1L)
                .startedAt(Instant.now())
                .timeLimit(30)
                .build();

        quizSubmissionDTO = new QuizSubmissionDTO();
        quizSubmissionDTO.setQuizId(1L);
        quizSubmissionDTO.setUserId(1L);

        quizResultResponseDTO = new QuizResultResponseDTO();
        quizResultResponseDTO.setScore(80);
    }

    // ✅ Test: getAllQuizzes
    @Test
    void testGetAllQuizzes() {
        when(userService.getUserById(1L)).thenReturn(user);
        when(quizService.getAllQuizzes(user.getRole())).thenReturn(List.of(quizDTO));

        ResponseEntity<List<QuizDTO>> response = participantController.getAllQuizzes(1L);

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Java Basics Quiz", response.getBody().get(0).getTitle());
        verify(quizService, times(1)).getAllQuizzes(user.getRole());
    }

    // ✅ Test: getQuiz
    @Test
    void testGetQuiz() {
        when(quizService.getQuizWithQuestions(1L, 1L)).thenReturn(quizDTO);

        ResponseEntity<QuizDTO> response = participantController.getQuiz(1L, 1L);

        assertNotNull(response.getBody());
        assertEquals("Java Basics Quiz", response.getBody().getTitle());
        verify(quizService, times(1)).getQuizWithQuestions(1L, 1L);
    }

    // ✅ Test: getUserAttempts
    @Test
    void testGetUserAttempts() {
        when(attemptService.getAttemptsByUser(1L)).thenReturn(List.of(attempt));

        ResponseEntity<List<Attempt>> response = participantController.getUserAttempts(1L);

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getQuizId());
        verify(attemptService, times(1)).getAttemptsByUser(1L);
    }

    // ✅ Test: submitQuiz
    @Test
    void testSubmitQuiz() {
        when(quizService.submitQuiz(quizSubmissionDTO)).thenReturn(quizResultResponseDTO);

        ResponseEntity<QuizResultResponseDTO> response = participantController.submitQuiz(quizSubmissionDTO);

        assertNotNull(response.getBody());
        assertEquals(80, response.getBody().getScore());
        verify(quizService, times(1)).submitQuiz(quizSubmissionDTO);
    }

    // ✅ Test: startQuiz
    @Test
    void testStartQuiz() {
        when(quizService.getQuizById(1L)).thenReturn(quiz);
        when(attemptService.saveAttempt(any(Attempt.class))).thenReturn(attempt);
        when(quizService.getQuizWithQuestions(1L, 1L)).thenReturn(quizDTO);

        ResponseEntity<Map<String, Object>> response = participantController.startQuiz(1L, 1L);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("quiz"));
        QuizDTO returnedQuiz = (QuizDTO) response.getBody().get("quiz");
        assertEquals("Java Basics Quiz", returnedQuiz.getTitle());
        verify(attemptService, times(1)).saveAttempt(any(Attempt.class));
        verify(quizService, times(1)).getQuizWithQuestions(1L, 1L);
    }
}
