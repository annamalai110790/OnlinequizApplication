package com.quizapplication.quiz.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.quizapplication.quiz.entity.Attempt;

import jakarta.transaction.Transactional;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    // Fetch all attempts by a user ordered by startedAt descending
    List<Attempt> findByUserIdOrderByStartedAtDesc(Long userId);

    // Fetch attempts by user and quiz ordered by startedAt descending
    List<Attempt> findByUserIdAndQuizIdOrderByStartedAtDesc(Long userId, Long quizId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Attempt a WHERE a.quizId = :quizId")
    void deleteAllByQuizId(Long quizId);

    List<Attempt> findByUserIdAndQuizIdAndFinishedAtIsNull(Long userId, Long quizId);

    List<Attempt> findByQuizId(Long quizId);

}
