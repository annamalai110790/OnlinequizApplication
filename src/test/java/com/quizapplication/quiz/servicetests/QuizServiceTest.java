package com.quizapplication.quiz.servicetests;

import com.quizapplication.quiz.dto.*;
import com.quizapplication.quiz.entity.*;
import com.quizapplication.quiz.repositories.*;
import com.quizapplication.quiz.services.QuizService;
import com.quizapplication.quiz.services.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private AttemptRepository attemptRepository;

    @InjectMocks
    private QuizService quizService;

    private User adminUser;
    private Quiz quiz;
    private QuizDTO quizDTO;
    private QuestionResponseDTO questionDTO;

    @BeforeEach
    void setup() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setFullName("Admin");
        adminUser.setRole(Role.ADMIN);

        quiz = new Quiz();
        quiz.setId(1L);
        quiz.setTitle("Java Quiz");
        quiz.setCategory("Programming");
        quiz.setCreatedBy(1L);

        questionDTO = new QuestionResponseDTO();
        questionDTO.setQuestion("What is Java?");
        questionDTO.setOptionA("Language");
        questionDTO.setOptionB("OS");
        questionDTO.setOptionC("Database");
        questionDTO.setOptionD("Browser");
        questionDTO.setCorrectAnswer("A");

        quizDTO = new QuizDTO();
        quizDTO.setTitle("Java Quiz");
        quizDTO.setCategory("Programming");
        quizDTO.setAdminId(1L);
        quizDTO.setQuestions(Collections.nCopies(10, questionDTO));
    }

    @Test
    void testAddQuizWithQuestions_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));
        // Return the same Quiz object passed to save
        when(quizRepository.save(any(Quiz.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Quiz savedQuiz = quizService.addQuizWithQuestions(quizDTO);

        assertNotNull(savedQuiz);
        assertEquals("Java Quiz", savedQuiz.getTitle());
        assertEquals(10, savedQuiz.getQuestions().size()); // now this works
    }

    @Test
    void testAddQuizWithQuestions_AdminNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            quizService.addQuizWithQuestions(quizDTO);
        });

        assertEquals("Admin not found with ID: 1", exception.getMessage());
    }

    @Test
    void testGetQuizzesByAdmin() {
        quiz.setQuestions(Collections.emptyList());
        when(quizRepository.findByCreatedBy(1L)).thenReturn(Collections.singletonList(quiz));

        List<QuizDTO> quizzes = quizService.getQuizzesByAdmin(1L);

        assertEquals(1, quizzes.size());
        assertEquals("Java Quiz", quizzes.get(0).getTitle());
    }

    @Test
    void testGetQuizById_Success() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        Quiz result = quizService.getQuizById(1L);

        assertNotNull(result);
        assertEquals("Java Quiz", result.getTitle());
    }

    @Test
    void testGetQuizById_NotFound() {
        when(quizRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> quizService.getQuizById(1L));
    }

    @Test
    void testSubmitQuiz_Success() {
        User participant = new User();
        participant.setId(2L);
        participant.setRole(Role.PARTICIPANT);

        Question question = new Question();
        question.setId(1L);
        question.setQuestion("Q1");
        question.setCorrectAnswer("A");

        quiz.setQuestions(Collections.singletonList(question));

        QuizSubmissionDTO submissionDTO = new QuizSubmissionDTO();
        submissionDTO.setUserId(2L);
        submissionDTO.setQuizId(1L);
        submissionDTO.setAnswers(Collections.singletonList(
                new UserAnswerDTO(1L, "A")));

        when(userService.getUserById(2L)).thenReturn(participant);
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(attemptRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(attemptRepository.findByUserIdAndQuizIdOrderByStartedAtDesc(2L, 1L))
                .thenReturn(Collections.emptyList());

        QuizResultResponseDTO result = quizService.submitQuiz(submissionDTO);

        assertEquals(1, result.getScore());
        assertEquals(1, result.getQuestionResults().size());
        verify(attemptRepository, times(1)).save(any());
    }
}
