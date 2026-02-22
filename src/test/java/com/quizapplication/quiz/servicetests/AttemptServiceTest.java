package com.quizapplication.quiz.servicetests;

import com.quizapplication.quiz.entity.Attempt;
import com.quizapplication.quiz.repositories.AttemptRepository;
import com.quizapplication.quiz.services.AttemptService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AttemptServiceTest {

    @Mock
    private AttemptRepository attemptRepository;

    @InjectMocks
    private AttemptService attemptService;

    private Attempt attempt1;
    private Attempt attempt2;

    @BeforeEach
    void setUp() {
        attempt1 = Attempt.builder()
                .userId(1L)
                .quizId(100L)
                .score(8)
                .startedAt(Instant.now())
                .build();

        attempt2 = Attempt.builder()
                .userId(1L)
                .quizId(100L)
                .score(10)
                .startedAt(Instant.now())
                .build();
    }

    @Test
    void testGetAttemptsByUser() {
        when(attemptRepository.findByUserIdOrderByStartedAtDesc(1L))
                .thenReturn(Arrays.asList(attempt1, attempt2));

        List<Attempt> attempts = attemptService.getAttemptsByUser(1L);

        assertNotNull(attempts);
        assertEquals(2, attempts.size());
        verify(attemptRepository, times(1)).findByUserIdOrderByStartedAtDesc(1L);
    }

    @Test
    void testGetPastAttempts() {
        when(attemptRepository.findByUserIdAndQuizIdOrderByStartedAtDesc(1L, 100L))
                .thenReturn(Arrays.asList(attempt1));

        List<Attempt> pastAttempts = attemptService.getPastAttempts(1L, 100L);

        assertNotNull(pastAttempts);
        assertEquals(1, pastAttempts.size());
        assertEquals(8, pastAttempts.get(0).getScore());
        verify(attemptRepository, times(1)).findByUserIdAndQuizIdOrderByStartedAtDesc(1L, 100L);
    }

    @Test
    void testSaveAttempt() {
        when(attemptRepository.save(any(Attempt.class))).thenReturn(attempt1);

        Attempt saved = attemptService.saveAttempt(attempt1);

        assertNotNull(saved);
        assertEquals(8, saved.getScore());
        verify(attemptRepository, times(1)).save(attempt1);
    }

    @Test
    void testGetParticipantsForQuiz() {
        when(attemptRepository.findByQuizId(100L))
                .thenReturn(Arrays.asList(attempt1, attempt2));

        List<Attempt> participants = attemptService.getParticipantsForQuiz(100L);

        assertNotNull(participants);
        assertEquals(2, participants.size());
        verify(attemptRepository, times(1)).findByQuizId(100L);
    }

    @Test
    void testCreateInitialAttempt() {
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Attempt initialAttempt = attemptService.createInitialAttempt(1L, 100L);

        assertNotNull(initialAttempt);
        assertEquals(1L, initialAttempt.getUserId());
        assertEquals(100L, initialAttempt.getQuizId()); // score defaults to 0 if builder sets default
        assertNotNull(initialAttempt.getStartedAt());
        verify(attemptRepository, times(1)).save(any(Attempt.class));
    }
}
