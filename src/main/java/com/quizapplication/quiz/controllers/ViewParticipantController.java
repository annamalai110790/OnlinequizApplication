package com.quizapplication.quiz.controllers;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.dto.QuizResultResponseDTO;
import com.quizapplication.quiz.dto.QuizSubmissionDTO;
import com.quizapplication.quiz.entity.Attempt;
import com.quizapplication.quiz.entity.Role;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.services.AttemptService;
import com.quizapplication.quiz.services.QuizService;
import com.quizapplication.quiz.services.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/participant")
@CrossOrigin(origins = "*")
public class ViewParticipantController {

    @Autowired
    private UserService userService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private AttemptService attemptService;

    // ===================== REDIRECT TO DASHBOARD =====================
    @GetMapping
    public String redirectToDashboard(@RequestParam String email, HttpSession session) {

        Optional<User> user = userService.findByEmail(email);
        if (user.isEmpty()) {
            return "redirect:/login";
        }

        session.setAttribute("userId", user.get().getId());
        session.setAttribute("userName", user.get().getFullName());
        session.setAttribute("userRole", user.get().getRole());

        return "redirect:/participant/dashboard";
    }

    // ======================== DASHBOARD =============================
    @GetMapping("/dashboard")
    public String participantDashboard(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("userId");
        String userName = (String) session.getAttribute("userName");
        Role role = (Role) session.getAttribute("userRole");

        if (userId == null)
            return "redirect:/login";

        // Get quizzes based on role (same logic as API)
        List<QuizDTO> quizzes = quizService.getAllQuizzes(role);

        model.addAttribute("userId", userId);
        model.addAttribute("userName", userName);
        model.addAttribute("quizzes", quizzes);

        return "participant"; // loads participant.html
    }

    // ===================== VIEW QUIZ PAGE ==========================
    @GetMapping("/quiz/{quizId}")
    public String viewQuiz(
            @PathVariable Long quizId,
            HttpSession session,
            Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/login";

        QuizDTO quiz = quizService.getQuizWithQuestions(quizId, userId);

        model.addAttribute("quiz", quiz);

        return "participant"; // participant.html
    }

    // ===================== START QUIZ WORKING ==============================
    @GetMapping("/start/{quizId}")
    public String startQuiz(
            @PathVariable Long quizId,
            HttpSession session,
            Model model) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        QuizDTO quiz = quizService.getQuizWithQuestions(quizId, userId);

        Attempt attempt = Attempt.builder()
                .userId(userId)
                .quizId(quizId)
                .startedAt(Instant.now())
                .timeLimit(quiz.getTimeLimit())
                .build();

        attempt = attemptService.saveAttempt(attempt);

        model.addAttribute("quiz", quiz);
        model.addAttribute("attempt", attempt);

        return "quizstart"; // dedicated page for quiz with timer
    }

    // ===================== SUBMIT QUIZ =============================
    @PostMapping("/submit")
    public String submitQuiz(
            @ModelAttribute QuizSubmissionDTO submissionDTO,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/login";

        submissionDTO.setUserId(userId);

        QuizResultResponseDTO result = quizService.submitQuiz(submissionDTO);

        redirectAttributes.addFlashAttribute("score", result.getScore());
        redirectAttributes.addFlashAttribute("message", result.getMessage());
        redirectAttributes.addFlashAttribute("totalQuestions", result.getTotalQuestions());

        return "redirect:/participant/result";
    }

    // ===================== QUIZ RESULT PAGE =========================
    @GetMapping("/result")
    public String quizResultPage(Model model) {
        return "participant";
    }

    // ===================== USER ATTEMPTS ============================
    @GetMapping("/attempts")
    public String userAttempts(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/login";

        List<Attempt> attempts = attemptService.getAttemptsByUser(userId);

        model.addAttribute("userId", userId);
        model.addAttribute("attempts", attempts);
        model.addAttribute("activePage", "attempts");

        return "participant";
    }

}
