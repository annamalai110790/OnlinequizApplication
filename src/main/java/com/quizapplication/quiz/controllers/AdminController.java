package com.quizapplication.quiz.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import com.quizapplication.quiz.dto.QuestionRequestDTO;
import com.quizapplication.quiz.dto.QuestionResponseDTO;
import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.entity.Role;

import com.quizapplication.quiz.services.QuestionService;
import com.quizapplication.quiz.services.QuizService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuestionService questionService;

    // To create a new quiz
    @PostMapping("/quiz")
    public ResponseEntity<Quiz> createQuiz(@RequestBody QuizDTO quizDTO) {

        if (quizDTO.getAdminId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Quiz created = quizService.addQuizWithQuestions(quizDTO);
        return ResponseEntity.ok(created);
    }

    // To get all quizzes
    @GetMapping("/quizzes")
    public ResponseEntity<List<QuizDTO>> getAll() {
        return ResponseEntity.ok(quizService.getAllQuizzes(Role.ADMIN));
    }

    // To update a quiz
    @PutMapping("/quiz/{id}")
    public ResponseEntity<Quiz> updateQuiz(@PathVariable Long id, @RequestBody QuizDTO quizDTO) {
        Quiz updated = quizService.updateQuizWithQuestions(id, quizDTO);
        return ResponseEntity.ok(updated);

    }

    // To delete a quiz
    @DeleteMapping("/quiz/{id}")
    public ResponseEntity<String> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok("Quiz deleted Successfully");
    }

    // To update a question
    @PutMapping("/question/{id}")
    public ResponseEntity<QuestionResponseDTO> updateQuestion(@PathVariable Long id,
            @RequestBody QuestionRequestDTO dto) {
        return ResponseEntity.ok(questionService.updateQuestion(id, dto));
    }

    // To get a specific quiz for a participant
    @GetMapping("/quiz/{quizId}/user/{userId}")
    public ResponseEntity<QuizDTO> getQuiz(
            @PathVariable Long quizId,
            @PathVariable Long userId) {

        return ResponseEntity.ok(quizService.getQuizWithQuestions(quizId, userId));
    }

    @DeleteMapping("/question/{id}")
    public ResponseEntity<String> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok("Question deleted successfully");
    }

}
