package com.quizapplication.quiz.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizSubmissionDTO {
    private Long quizId;
    private Long userId;
    private List<UserAnswerDTO> answers;
}
