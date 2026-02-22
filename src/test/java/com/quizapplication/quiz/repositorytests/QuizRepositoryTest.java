package com.quizapplication.quiz.repositorytests;

import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.repositories.QuizRepository;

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
class QuizRepositoryTest {

    @Mock
    private QuizRepository quizRepository;

    private Quiz quiz1;
    private Quiz quiz2;

    @BeforeEach
    void setup() {
        quiz1 = new Quiz();
        quiz1.setId(1L);
        quiz1.setTitle("Java Basics");
        quiz1.setCategory("Programming");
        quiz1.setCreatedBy(1L);

        quiz2 = new Quiz();
        quiz2.setId(2L);
        quiz2.setTitle("Spring Boot Quiz");
        quiz2.setCategory("Programming");
        quiz2.setCreatedBy(2L);
    }

    @Test
    void testFindByCategoryIgnoreCase() {
        when(quizRepository.findByCategoryIgnoreCase("Programming")).thenReturn(Arrays.asList(quiz1, quiz2));

        List<Quiz> quizzes = quizRepository.findByCategoryIgnoreCase("Programming");

        assertEquals(2, quizzes.size());
        assertEquals("Java Basics", quizzes.get(0).getTitle());
        assertEquals("Spring Boot Quiz", quizzes.get(1).getTitle());

        verify(quizRepository, times(1)).findByCategoryIgnoreCase("Programming");
    }

    @Test
    void testFindByCreatedBy() {
        when(quizRepository.findByCreatedBy(1L)).thenReturn(Arrays.asList(quiz1));

        List<Quiz> quizzes = quizRepository.findByCreatedBy(1L);

        assertEquals(1, quizzes.size());
        assertEquals("Java Basics", quizzes.get(0).getTitle());

        verify(quizRepository, times(1)).findByCreatedBy(1L);
    }

    @Test
    void testFindById() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz1));

        Optional<Quiz> quizOpt = quizRepository.findById(1L);

        assertTrue(quizOpt.isPresent());
        assertEquals("Java Basics", quizOpt.get().getTitle());

        verify(quizRepository, times(1)).findById(1L);
    }
}
