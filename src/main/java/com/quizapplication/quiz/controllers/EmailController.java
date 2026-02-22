package com.quizapplication.quiz.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quizapplication.quiz.services.EmailService;

@RestController
@RequestMapping("/api/test-email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @GetMapping("/send")
    public String testEmail() {
        emailService.sendRegistrationEmail("receiver@gmail.com", "Email User");
        return "Email sent successfully!";
    }
}
