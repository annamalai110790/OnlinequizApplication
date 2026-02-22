package com.quizapplication.quiz.controllertests;

import com.quizapplication.quiz.controllers.AdminController;
import com.quizapplication.quiz.dto.QuestionRequestDTO;
import com.quizapplication.quiz.dto.QuestionResponseDTO;
import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.entity.Role;
import com.quizapplication.quiz.services.QuestionService;
import com.quizapplication.quiz.services.QuizService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private QuizService quizService;

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private AdminController adminController;

    private Quiz quiz;
    private QuizDTO quizDTO;
    private QuestionRequestDTO questionRequestDTO;
    private QuestionResponseDTO questionResponseDTO;

    @BeforeEach
    void setup() {
        // Setup quiz entity
        quiz = new Quiz();
        quiz.setId(1L);
        quiz.setTitle("Java Basics Quiz");

        // Setup quiz DTO
        quizDTO = new QuizDTO();
        quizDTO.setAdminId(1L);
        quizDTO.setTitle("Java Basics Quiz");

        // Setup question DTOs
        questionRequestDTO = new QuestionRequestDTO();
        questionRequestDTO.setQuestion("What is Java?");
        questionRequestDTO.setOptionA("Programming Language");
        questionRequestDTO.setOptionB("Coffee");
        questionRequestDTO.setOptionC("Island");
        questionRequestDTO.setOptionD("Car");
        questionRequestDTO.setCorrectAnswer("Programming Language");

        questionResponseDTO = new QuestionResponseDTO();
        questionResponseDTO.setId(1L);
        questionResponseDTO.setQuestion("What is Java?");
        questionResponseDTO.setOptionA("Programming Language");
        questionResponseDTO.setOptionB("Coffee");
        questionResponseDTO.setOptionC("Island");
        questionResponseDTO.setOptionD("Car");
        questionResponseDTO.setCorrectAnswer("Programming Language");
    }

    // ✅ Test: createQuiz
    @Test
    void testCreateQuiz() {
        when(quizService.addQuizWithQuestions(quizDTO)).thenReturn(quiz);

        ResponseEntity<Quiz> response = adminController.createQuiz(quizDTO);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Java Basics Quiz", response.getBody().getTitle());
        verify(quizService, times(1)).addQuizWithQuestions(quizDTO);
    }

    // ✅ Test: getAll quizzes
    @Test
    void testGetAllQuizzes() {
        List<QuizDTO> quizList = new ArrayList<>();
        quizList.add(quizDTO);

        when(quizService.getAllQuizzes(Role.ADMIN)).thenReturn(quizList);

        ResponseEntity<List<QuizDTO>> response = adminController.getAll();

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(quizService, times(1)).getAllQuizzes(Role.ADMIN);
    }

    // ✅ Test: updateQuiz
    @Test
    void testUpdateQuiz() {
        Quiz updatedQuiz = new Quiz();
        updatedQuiz.setId(1L);
        updatedQuiz.setTitle("Advanced Java Quiz");

        when(quizService.updateQuizWithQuestions(1L, quizDTO)).thenReturn(updatedQuiz);

        ResponseEntity<Quiz> response = adminController.updateQuiz(1L, quizDTO);

        assertNotNull(response.getBody());
        assertEquals("Advanced Java Quiz", response.getBody().getTitle());
        verify(quizService, times(1)).updateQuizWithQuestions(1L, quizDTO);
    }

    // ✅ Test: deleteQuiz
    @Test
    void testDeleteQuiz() {
        doNothing().when(quizService).deleteQuiz(1L);

        ResponseEntity<String> response = adminController.deleteQuiz(1L);

        assertEquals("Quiz deleted Successfully", response.getBody());
        verify(quizService, times(1)).deleteQuiz(1L);
    }

    // ✅ Test: updateQuestion
    @Test
    void testUpdateQuestion() {
        when(questionService.updateQuestion(1L, questionRequestDTO)).thenReturn(questionResponseDTO);

        ResponseEntity<QuestionResponseDTO> response = adminController.updateQuestion(1L, questionRequestDTO);

        assertNotNull(response.getBody());
        assertEquals("What is Java?", response.getBody().getQuestion());
        verify(questionService, times(1)).updateQuestion(1L, questionRequestDTO);
    }

    // ✅ Test: getQuiz by id and user
    @Test
    void testGetQuiz() {
        when(quizService.getQuizWithQuestions(1L, 1L)).thenReturn(quizDTO);

        ResponseEntity<QuizDTO> response = adminController.getQuiz(1L, 1L);

        assertNotNull(response.getBody());
        assertEquals("Java Basics Quiz", response.getBody().getTitle());
        verify(quizService, times(1)).getQuizWithQuestions(1L, 1L);
    }

    // ✅ Test: deleteQuestion
    @Test
    void testDeleteQuestion() {
        doNothing().when(questionService).deleteQuestion(1L);

        ResponseEntity<String> response = adminController.deleteQuestion(1L);

        assertEquals("Question deleted successfully", response.getBody());
        verify(questionService, times(1)).deleteQuestion(1L);
    }
}
