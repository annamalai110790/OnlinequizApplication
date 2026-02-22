package com.quizapplication.quiz.servicetests;

import com.quizapplication.quiz.dto.UserLoginDTO;
import com.quizapplication.quiz.dto.UserResponseDTO;
import com.quizapplication.quiz.dto.UserSignupDTO;
import com.quizapplication.quiz.entity.Role;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.repositories.UserRepository;
import com.quizapplication.quiz.services.EmailService;
import com.quizapplication.quiz.services.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserService userService;

    private UserSignupDTO signupDTO;
    private UserLoginDTO loginDTO;
    private User user;

    @BeforeEach
    void setup() {
        signupDTO = new UserSignupDTO();
        signupDTO.setFullName("John Doe");
        signupDTO.setEmail("john@example.com");
        signupDTO.setPassword("password123");
        signupDTO.setRole(Role.PARTICIPANT);

        loginDTO = new UserLoginDTO();
        loginDTO.setEmail("john@example.com");
        loginDTO.setPassword("password123");

        user = new User();
        user.setId(1L);
        user.setFullName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.PARTICIPANT);
    }

    @Test
    void testRegisterUser_Success() {
        when(userRepository.findByEmail(signupDTO.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(signupDTO.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponseDTO response = userService.registerUser(signupDTO);

        assertNotNull(response);
        assertEquals("John Doe", response.getFullName());
        verify(emailService, times(1)).sendRegistrationEmail(user.getEmail(), user.getFullName());
    }

    @Test
    void testRegisterUser_EmailAlreadyExists() {
        when(userRepository.findByEmail(signupDTO.getEmail())).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.registerUser(signupDTO);
        });

        assertEquals("Email already registered", exception.getMessage());
    }

    @Test
    void testLoginUser_Success() {
        when(userRepository.findByEmail(loginDTO.getEmail().toLowerCase())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())).thenReturn(true);

        User loggedIn = userService.Userlogin(loginDTO);

        assertNotNull(loggedIn);
        assertEquals(user.getEmail(), loggedIn.getEmail());
    }

    @Test
    void testLoginUser_InvalidPassword() {
        when(userRepository.findByEmail(loginDTO.getEmail().toLowerCase())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.Userlogin(loginDTO);
        });

        assertEquals("Invalid email or password", exception.getMessage());
    }

    @Test
    void testLoginUser_EmailNotFound() {
        when(userRepository.findByEmail(loginDTO.getEmail().toLowerCase())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.Userlogin(loginDTO);
        });

        assertEquals("Invalid email or password", exception.getMessage());
    }

    @Test
    void testMyProfile() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDTO profile = userService.myProfile(1L);

        assertNotNull(profile);
        assertEquals("John Doe", profile.getFullName());
    }

    @Test
    void testGetUserByEmail() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));

        UserResponseDTO response = userService.getUserByEmail("john@example.com");

        assertEquals("John Doe", response.getFullName());
    }

}
