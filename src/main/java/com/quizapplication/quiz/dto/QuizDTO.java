package com.quizapplication.quiz.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuizDTO {
    private Long id;
    private String title;
    private String category;
    private String description;
    private int timeLimit;
    private List<QuestionResponseDTO> questions;
    private Long adminId;

}
