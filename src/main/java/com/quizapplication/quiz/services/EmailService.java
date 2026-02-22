package com.quizapplication.quiz.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;// same as in properties

    /**
     * Sends a registration success email.
     */
    public void sendRegistrationEmail(String toEmail, String userName) {
        String subject = "Welcome to QuizApp!";
        String body = "Hi " + userName + ",\n\n"
                + "🎉 Your registration is successful! You can now log in and start taking quizzes.\n\n"
                + "Best regards,\nQuizApp Team";

        sendEmail(toEmail, subject, body);
    }

    /**
     * Generic method to send an email.
     */
    private void sendEmail(String toEmail, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

}
