package com.quizapplication.quiz.repositorytests;

import com.quizapplication.quiz.entity.Question;
import com.quizapplication.quiz.repositories.QuestionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class QuestionRepositoryTest {

    @Mock
    private QuestionRepository questionRepository;

    private Question question1;
    private Question question2;

    @BeforeEach
    void setup() {
        question1 = new Question();
        question1.setId(1L);
        question1.setQuestion("What is Java?");
        question1.setQuiz(null); // or mock a quiz if needed

        question2 = new Question();
        question2.setId(2L);
        question2.setQuestion("What is Spring Boot?");
        question2.setQuiz(null);
    }

    @Test
    void testFindByQuizId() {
        when(questionRepository.findByQuizId(1L)).thenReturn(Arrays.asList(question1, question2));

        List<Question> questions = questionRepository.findByQuizId(1L);

        assertEquals(2, questions.size());
        assertEquals("What is Java?", questions.get(0).getQuestion());
        assertEquals("What is Spring Boot?", questions.get(1).getQuestion());

        verify(questionRepository, times(1)).findByQuizId(1L);
    }

    @Test
    void testFindById() {
        when(questionRepository.findById(1L)).thenReturn(Optional.of(question1));

        Optional<Question> questionOpt = questionRepository.findById(1L);

        assertTrue(questionOpt.isPresent());
        assertEquals("What is Java?", questionOpt.get().getQuestion());

        verify(questionRepository, times(1)).findById(1L);
    }

    @Test
    void testFindAll() {
        when(questionRepository.findAll()).thenReturn(Arrays.asList(question1, question2));

        List<Question> questions = questionRepository.findAll();

        assertEquals(2, questions.size());
        verify(questionRepository, times(1)).findAll();
    }
}
