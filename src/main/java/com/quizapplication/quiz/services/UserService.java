package com.quizapplication.quiz.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.quizapplication.quiz.dto.UserLoginDTO;
import com.quizapplication.quiz.dto.UserResponseDTO;
import com.quizapplication.quiz.dto.UserSignupDTO;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.repositories.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    /**
     * Registers a new user after validating email uniqueness.
     */
    public UserResponseDTO registerUser(UserSignupDTO dto) {

        // Manual validations

        // Name validation — should not be empty and at least 3 characters
        if (dto.getFullName() == null || dto.getFullName().trim().length() < 3) {
            throw new RuntimeException("Full name must be at least 3 characters long");
        }

        // Email validation
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        if (dto.getEmail() == null || !dto.getEmail().matches(emailRegex)) {
            throw new RuntimeException("Invalid email format");
        }

        // Password validation
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters long");
        }
        // Check if the email already exists
        Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // Create and save user
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // encrypt password
        user.setRole(dto.getRole());
        userRepository.save(user);

        // Send registration email
        emailService.sendRegistrationEmail(user.getEmail(), user.getFullName());

        // Return safe response
        return new UserResponseDTO(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole());
    }

    /**
     * Validates login credentials.
     */
    public User Userlogin(UserLoginDTO dto) {
        User user = userRepository.findByEmail(dto.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword()))
            throw new IllegalArgumentException("Invalid email or password");

        return user;
    }

    public UserResponseDTO myProfile(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return new UserResponseDTO(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    // Add this method
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
    }

    /**
     * Checks if the email already exists in the database.
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Fetches user details by email (used for session setup after login).
     */
    public UserResponseDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserResponseDTO(user.getId(), user.getFullName(), user.getEmail(),
                user.getRole());
    }

    /**
     * Finds user entity by email
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));
    }
}
