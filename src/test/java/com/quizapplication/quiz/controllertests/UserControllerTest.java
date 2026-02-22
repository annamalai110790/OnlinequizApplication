package com.quizapplication.quiz.controllertests;

import com.quizapplication.quiz.controllers.UserController;
import com.quizapplication.quiz.dto.UserLoginDTO;
import com.quizapplication.quiz.dto.UserResponseDTO;
import com.quizapplication.quiz.dto.UserSignupDTO;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.services.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private UserSignupDTO signupDTO;
    private UserLoginDTO loginDTO;
    private UserResponseDTO userResponseDTO;

    @BeforeEach
    void setup() {
        signupDTO = new UserSignupDTO();
        signupDTO.setFullName("kanimozhi");
        signupDTO.setEmail("kanimozhi@example.com");
        signupDTO.setPassword("password123");

        loginDTO = new UserLoginDTO();
        loginDTO.setEmail("kanimozhi@example.com");
        loginDTO.setPassword("password123");

        userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(1L);
        userResponseDTO.setFullName("kanimozhi");
        userResponseDTO.setEmail("kanimozhi@example.com");
    }

    // ✅ Test: signUp
    @Test
    void testSignUp() {
        when(userService.registerUser(signupDTO)).thenReturn(userResponseDTO);

        ResponseEntity<UserResponseDTO> response = userController.signUp(signupDTO);

        assertNotNull(response.getBody());
        assertEquals(201, response.getStatusCodeValue());
        assertEquals("kanimozhi", response.getBody().getFullName());
        verify(userService, times(1)).registerUser(signupDTO);
    }

    // ✅ Test: login
    @Test
    void testLogin() {
        // assuming Userlogin returns User
        when(userService.Userlogin(loginDTO)).thenReturn(new User());

        ResponseEntity<String> response = userController.login(loginDTO);

        assertEquals(202, response.getStatusCodeValue());
        assertEquals("Login Successful!", response.getBody());

        verify(userService, times(1)).Userlogin(loginDTO);
    }

    // ✅ Test: profile
    @Test
    void testProfile() {
        when(userService.myProfile(1L)).thenReturn(userResponseDTO);

        ResponseEntity<UserResponseDTO> response = userController.profile(1L);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("kanimozhi", response.getBody().getFullName());
        verify(userService, times(1)).myProfile(1L);
    }
}
