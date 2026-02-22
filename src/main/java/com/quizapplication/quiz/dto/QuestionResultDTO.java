package com.quizapplication.quiz.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionResultDTO {

    private Long questionId;
    private String question;
    private String selectedOption;
    private String correctAnswer;
}
