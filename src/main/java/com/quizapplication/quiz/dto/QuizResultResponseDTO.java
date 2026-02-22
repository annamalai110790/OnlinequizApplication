package com.quizapplication.quiz.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuizResultResponseDTO {

    private Integer score;
    private Integer totalQuestions;
    private String message;
    private List<AttemptDTO> pastAttempts;
    private List<QuestionResultDTO> questionResults;

}
