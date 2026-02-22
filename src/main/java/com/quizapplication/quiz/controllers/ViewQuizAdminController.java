package com.quizapplication.quiz.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.quizapplication.quiz.dto.QuestionRequestDTO;
import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.services.QuestionService;
import com.quizapplication.quiz.services.QuizService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class ViewQuizAdminController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuestionService questionService;

    // =================== ADMIN DASHBOARD ===================
    @GetMapping("/dashboard")
    public String adminDashboard(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("userId");
        String userName = (String) session.getAttribute("userName");

        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("userId", userId);
        model.addAttribute("userName", userName);
        model.addAttribute("quizzes", quizService.getQuizzesByAdmin(userId));

        return "admin";
    }

    // =================== CREATE QUIZ ===================
    @PostMapping("/quiz/create")
    public String createQuiz(@ModelAttribute QuizDTO quizDTO, HttpSession session) {
        Long adminId = (Long) session.getAttribute("userId"); // FIXED
        quizDTO.setAdminId(adminId);
        quizService.addQuizWithQuestions(quizDTO);
        return "redirect:/admin/dashboard";
    }

    // =================== EDIT QUIZ PAGE ===================
    @GetMapping("/quiz/edit/{id}")
    public String editQuizPage(@PathVariable Long id, Model model) {
        Quiz quiz = quizService.getQuizById(id);
        model.addAttribute("quiz", quiz);
        return "admin";
    }

    // =================== UPDATE QUIZ ===================
    @PostMapping("/quiz/update/{id}")
    public String updateQuiz(@PathVariable Long id, @ModelAttribute QuizDTO quizDTO) {
        quizService.updateQuizWithQuestions(id, quizDTO);
        return "redirect:/admin/dashboard";
    }

    // =================== DELETE QUIZ ===================
    @GetMapping("/quiz/delete/{id}")
    public String deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return "redirect:/admin/dashboard";
    }

    // =================== VIEW QUESTIONS OF QUIZ ===================
    @GetMapping("/quiz/{quizId}/questions")
    public String viewQuestions(@PathVariable Long quizId, Model model) {

        Quiz quiz = quizService.getQuizById(quizId);

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", quiz.getQuestions());

        return "admin";
    }

    // =================== UPDATE A QUESTION ===================
    @PostMapping("/question/update/{id}")
    public String updateQuestion(@PathVariable Long id, @ModelAttribute QuestionRequestDTO dto) {
        questionService.updateQuestion(id, dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/quiz/{quizId}/participants/view")
    public String showParticipantsPage(@PathVariable Long quizId,
            Model model,
            HttpSession session) {

        Long loggedInUserId = (Long) session.getAttribute("userId");

        model.addAttribute("quizId", quizId);
        model.addAttribute("loggedInUserId", loggedInUserId);

        return "participants";
    }

}
