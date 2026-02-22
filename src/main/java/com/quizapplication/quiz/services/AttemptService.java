package com.quizapplication.quiz.services;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quizapplication.quiz.entity.Attempt;

import com.quizapplication.quiz.repositories.AttemptRepository;

@Service
public class AttemptService {
    @Autowired
    private AttemptRepository attemptRepository;

    public List<Attempt> getAttemptsByUser(Long userId) {
        return attemptRepository.findByUserIdOrderByStartedAtDesc(userId);
    }

    public List<Attempt> getPastAttempts(Long userId, Long quizId) {
        return attemptRepository.findByUserIdAndQuizIdOrderByStartedAtDesc(userId, quizId);
    }

    public Attempt saveAttempt(Attempt attempt) {
        return attemptRepository.save(attempt);
    }

    public List<Attempt> getParticipantsForQuiz(Long quizId) {
        return attemptRepository.findByQuizId(quizId);
    }

    /**
     * Creates and saves an initial attempt record when a participant starts a quiz.
     * Score is initially 0, and startedAt is set.
     */
    public Attempt createInitialAttempt(Long userId, Long quizId) {
        Attempt attempt = Attempt.builder()
                .userId(userId)
                .quizId(quizId)// Start with score 0
                .startedAt(Instant.now())
                .build();
        return attemptRepository.save(attempt);
    }
}