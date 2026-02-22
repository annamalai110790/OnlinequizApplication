package com.quizapplication.quiz.controllertests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import com.quizapplication.quiz.controllers.ViewQuizAdminController;
import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.dto.QuestionRequestDTO;
import com.quizapplication.quiz.entity.Question;
import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.services.QuestionService;
import com.quizapplication.quiz.services.QuizService;

@ExtendWith(MockitoExtension.class)
class ViewQuizAdminControllerTest {

    @Mock
    private QuizService quizService;

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private ViewQuizAdminController controller;

    @Mock
    private HttpSession session;

    @Mock
    private Model model;

    private Quiz quiz;
    private QuizDTO quizDTO;
    private QuestionRequestDTO questionDTO;

    @BeforeEach
    void setup() {
        quiz = new Quiz();
        quiz.setId(1L);
        quiz.setTitle("Java Quiz");

        quizDTO = new QuizDTO();
        quizDTO.setTitle("Java Quiz DTO");

        questionDTO = new QuestionRequestDTO();
        questionDTO.setQuestion("What is Java?");
        questionDTO.setCorrectAnswer("Programming Language");
    }

    // =================== ADMIN DASHBOARD ===================
    @Test
    void testAdminDashboard() {
        // Stub session attributes
        when(session.getAttribute("userId")).thenReturn(1L);
        when(session.getAttribute("userName")).thenReturn("Admin");

        QuizDTO quizDTO = new QuizDTO();
        quizDTO.setId(1L);
        quizDTO.setTitle("Java Quiz");

        // Call controller method
        String view = controller.adminDashboard(session, model);

        // Verify view and model
        assertEquals("admin", view);
        verify(model).addAttribute("userId", 1L);
        verify(model).addAttribute("userName", "Admin");

    }

    @Test
    void testAdminDashboard_RedirectWhenNoUser() {
        when(session.getAttribute("userId")).thenReturn(null);

        String view = controller.adminDashboard(session, model);

        assertEquals("redirect:/login", view);
    }

    // =================== CREATE QUIZ ===================
    @Test
    void testCreateQuiz() {
        when(session.getAttribute("userId")).thenReturn(1L);

        String view = controller.createQuiz(quizDTO, session);

        assertEquals("redirect:/admin/dashboard", view);
        assertEquals(1L, quizDTO.getAdminId());
        verify(quizService).addQuizWithQuestions(quizDTO);
    }

    // =================== EDIT QUIZ PAGE ===================
    @Test
    void testEditQuizPage() {
        when(quizService.getQuizById(1L)).thenReturn(quiz);

        String view = controller.editQuizPage(1L, model);

        assertEquals("admin", view);
        verify(model).addAttribute("quiz", quiz);
    }

    // =================== UPDATE QUIZ ===================
    @Test
    void testUpdateQuiz() {
        String view = controller.updateQuiz(1L, quizDTO);

        assertEquals("redirect:/admin/dashboard", view);
        verify(quizService).updateQuizWithQuestions(1L, quizDTO);
    }

    // =================== DELETE QUIZ ===================
    @Test
    void testDeleteQuiz() {
        String view = controller.deleteQuiz(1L);

        assertEquals("redirect:/admin/dashboard", view);
        verify(quizService).deleteQuiz(1L);
    }

    // =================== VIEW QUESTIONS OF QUIZ ===================
    @Test
    void testViewQuestions() {
        quiz.setQuestions(List.of(new Question()));
        when(quizService.getQuizById(1L)).thenReturn(quiz);

        String view = controller.viewQuestions(1L, model);

        assertEquals("admin", view);
        verify(model).addAttribute("quiz", quiz);
        verify(model).addAttribute("questions", quiz.getQuestions());
    }

    // =================== UPDATE A QUESTION ===================
    @Test
    void testUpdateQuestion() {
        String view = controller.updateQuestion(1L, questionDTO);

        assertEquals("redirect:/admin/dashboard", view);
        verify(questionService).updateQuestion(1L, questionDTO);
    }

    // =================== VIEW PARTICIPANTS PAGE ===================
    @Test
    void testShowParticipantsPage() {
        when(session.getAttribute("userId")).thenReturn(1L);

        String view = controller.showParticipantsPage(10L, model, session);

        assertEquals("participants", view);
        verify(model).addAttribute("quizId", 10L);
        verify(model).addAttribute("loggedInUserId", 1L);
    }
}
