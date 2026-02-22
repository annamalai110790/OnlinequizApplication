package com.quizapplication.quiz.controllertests;

import com.quizapplication.quiz.controllers.ViewParticipantController;
import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.dto.QuizResultResponseDTO;
import com.quizapplication.quiz.dto.QuizSubmissionDTO;
import com.quizapplication.quiz.entity.Attempt;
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

import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ViewParticipantControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private QuizService quizService;

    @Mock
    private AttemptService attemptService;

    @Mock
    private Model model;

    @InjectMocks
    private ViewParticipantController controller;

    private MockHttpSession session;
    private User user;
    private QuizDTO quizDTO;
    private Attempt attempt;
    private QuizSubmissionDTO submissionDTO;
    private QuizResultResponseDTO resultDTO;

    @BeforeEach
    void setup() {
        session = new MockHttpSession();

        user = new User();
        user.setId(1L);
        user.setFullName("Kanimozhi");
        user.setRole(Role.PARTICIPANT);

        quizDTO = new QuizDTO();
        quizDTO.setId(1L);
        quizDTO.setTitle("Java Basics Quiz");
        quizDTO.setTimeLimit(30);

        attempt = Attempt.builder()
                .userId(1L)
                .quizId(1L)
                .startedAt(Instant.now())
                .timeLimit(30)
                .build();

        submissionDTO = new QuizSubmissionDTO();
        submissionDTO.setQuizId(1L);

        resultDTO = new QuizResultResponseDTO();
        resultDTO.setScore(80);
        resultDTO.setMessage("Well Done!");
        resultDTO.setTotalQuestions(10);
    }

    // ✅ Test: redirectToDashboard — user exists
    @Test
    void testRedirectToDashboard_UserExists() {
        when(userService.findByEmail("kanimozhi@example.com")).thenReturn(Optional.of(user));

        String view = controller.redirectToDashboard("kanimozhi@example.com", session);

        assertEquals("redirect:/participant/dashboard", view);
        assertEquals(1L, session.getAttribute("userId"));
        assertEquals("Kanimozhi", session.getAttribute("userName"));
        assertEquals(Role.PARTICIPANT, session.getAttribute("userRole"));
    }

    // ✅ Test: redirectToDashboard — user not found
    @Test
    void testRedirectToDashboard_UserNotFound() {
        when(userService.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        String view = controller.redirectToDashboard("unknown@example.com", session);

        assertEquals("redirect:/login", view);
    }

    // ✅ Test: participantDashboard
    @Test
    void testParticipantDashboard() {
        session.setAttribute("userId", 1L);
        session.setAttribute("userName", "Kanimozhi");
        session.setAttribute("userRole", Role.PARTICIPANT);

        when(quizService.getAllQuizzes(Role.PARTICIPANT)).thenReturn(List.of(quizDTO));

        String view = controller.participantDashboard(session, model);

        assertEquals("participant", view);
        verify(model, times(1)).addAttribute("userId", 1L);
        verify(model, times(1)).addAttribute("userName", "Kanimozhi");
        verify(model, times(1)).addAttribute("quizzes", List.of(quizDTO));
    }

    // ✅ Test: viewQuiz
    @Test
    void testViewQuiz() {
        session.setAttribute("userId", 1L);
        when(quizService.getQuizWithQuestions(1L, 1L)).thenReturn(quizDTO);

        String view = controller.viewQuiz(1L, session, model);

        assertEquals("participant", view);
        verify(model, times(1)).addAttribute("quiz", quizDTO);
    }

    // ✅ Test: startQuiz
    @Test
    void testStartQuiz() {
        session.setAttribute("userId", 1L);
        when(quizService.getQuizWithQuestions(1L, 1L)).thenReturn(quizDTO);
        when(attemptService.saveAttempt(any(Attempt.class))).thenReturn(attempt);

        String view = controller.startQuiz(1L, session, model);

        assertEquals("quizstart", view);
        verify(model, times(1)).addAttribute("quiz", quizDTO);
        verify(model, times(1)).addAttribute("attempt", attempt);
    }

    // ✅ Test: submitQuiz
    @Test
    void testSubmitQuiz() {
        // Set session attributes
        session.setAttribute("userId", 1L);

        // Mock the service call
        when(quizService.submitQuiz(submissionDTO)).thenReturn(resultDTO);

        // ✅ Use Mockito to mock RedirectAttributes
        RedirectAttributes redirectAttributes = mock(RedirectAttributes.class);

        // Call the controller method
        String view = controller.submitQuiz(submissionDTO, session, redirectAttributes);

        // Assert the returned view
        assertEquals("redirect:/participant/result", view);

        // Verify that flash attributes were set
        verify(redirectAttributes).addFlashAttribute("score", 80);
        verify(redirectAttributes).addFlashAttribute("message", "Well Done!");
        verify(redirectAttributes).addFlashAttribute("totalQuestions", 10);
    }

    // ✅ Test: userAttempts
    @Test
    void testUserAttempts() {
        session.setAttribute("userId", 1L);
        when(attemptService.getAttemptsByUser(1L)).thenReturn(List.of(attempt));

        String view = controller.userAttempts(session, model);

        assertEquals("participant", view);
        verify(model, times(1)).addAttribute("userId", 1L);
        verify(model, times(1)).addAttribute("attempts", List.of(attempt));
        verify(model, times(1)).addAttribute("activePage", "attempts");
    }

}