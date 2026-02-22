package com.quizapplication.quiz.repositorytests;

import com.quizapplication.quiz.entity.Attempt;
import com.quizapplication.quiz.repositories.AttemptRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AttemptRepositoryTest {

    @Mock
    private AttemptRepository attemptRepository;

    private Attempt attempt1;
    private Attempt attempt2;

    @BeforeEach
    void setup() {
        attempt1 = Attempt.builder()
                .id(1L)
                .userId(1L)
                .quizId(1L)
                .score(5)
                .startedAt(Instant.now())
                .finishedAt(Instant.now())
                .build();

        attempt2 = Attempt.builder()
                .id(2L)
                .userId(1L)
                .quizId(1L)
                .score(8)
                .startedAt(Instant.now())
                .finishedAt(null)
                .build();
    }

    @Test
    void testFindByUserIdOrderByStartedAtDesc() {
        when(attemptRepository.findByUserIdOrderByStartedAtDesc(1L))
                .thenReturn(Arrays.asList(attempt2, attempt1));

        List<Attempt> attempts = attemptRepository.findByUserIdOrderByStartedAtDesc(1L);

        assertEquals(2, attempts.size());
        assertEquals(attempt2.getId(), attempts.get(0).getId());
        verify(attemptRepository, times(1)).findByUserIdOrderByStartedAtDesc(1L);
    }

    @Test
    void testFindByUserIdAndQuizIdOrderByStartedAtDesc() {
        when(attemptRepository.findByUserIdAndQuizIdOrderByStartedAtDesc(1L, 1L))
                .thenReturn(Arrays.asList(attempt1, attempt2));

        List<Attempt> attempts = attemptRepository.findByUserIdAndQuizIdOrderByStartedAtDesc(1L, 1L);

        assertEquals(2, attempts.size());
        verify(attemptRepository, times(1)).findByUserIdAndQuizIdOrderByStartedAtDesc(1L, 1L);
    }

    @Test
    void testDeleteAllByQuizId() {
        doNothing().when(attemptRepository).deleteAllByQuizId(1L);

        attemptRepository.deleteAllByQuizId(1L);

        verify(attemptRepository, times(1)).deleteAllByQuizId(1L);
    }

    @Test
    void testFindByUserIdAndQuizIdAndFinishedAtIsNull() {
        when(attemptRepository.findByUserIdAndQuizIdAndFinishedAtIsNull(1L, 1L))
                .thenReturn(Arrays.asList(attempt2));

        List<Attempt> attempts = attemptRepository.findByUserIdAndQuizIdAndFinishedAtIsNull(1L, 1L);

        assertEquals(1, attempts.size());
        assertNull(attempts.get(0).getFinishedAt());
        verify(attemptRepository, times(1))
                .findByUserIdAndQuizIdAndFinishedAtIsNull(1L, 1L);
    }

    @Test
    void testFindByQuizId() {
        when(attemptRepository.findByQuizId(1L))
                .thenReturn(Arrays.asList(attempt1, attempt2));

        List<Attempt> attempts = attemptRepository.findByQuizId(1L);

        assertEquals(2, attempts.size());
        verify(attemptRepository, times(1)).findByQuizId(1L);
    }
}
