package com.quizapplication.quiz.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AttemptResponseDTO {
    private Long userId;
    private Long quizId;
    private String userName;
    private Integer score;
    private LocalDateTime submittedAt;
}
