package com.quizapplication.quiz.controllertests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;

import com.quizapplication.quiz.controllers.ViewUserController;
import com.quizapplication.quiz.dto.UserLoginDTO;
import com.quizapplication.quiz.dto.UserResponseDTO;
import com.quizapplication.quiz.dto.UserSignupDTO;
import com.quizapplication.quiz.entity.Role;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.services.UserService;

@ExtendWith(MockitoExtension.class)
class ViewUserControllerTest {

    @InjectMocks
    private ViewUserController controller;

    @Mock
    private UserService userService;

    @Mock
    private Model model;

    @Mock
    private HttpSession session;

    @Mock
    private RedirectAttributes redirectAttributes;

    private UserSignupDTO signupDTO;
    private UserLoginDTO loginDTO;
    private User user;
    private UserResponseDTO userResponseDTO;

    @BeforeEach
    void setup() {
        signupDTO = new UserSignupDTO();
        signupDTO.setFullName("John Doe");
        signupDTO.setEmail("john@example.com");
        signupDTO.setPassword("password");
        signupDTO.setRole(Role.PARTICIPANT);

        loginDTO = new UserLoginDTO();
        loginDTO.setEmail("john@example.com");
        loginDTO.setPassword("password");

        user = new User();
        user.setId(1L);
        user.setFullName("John Doe");
        user.setEmail("john@example.com");
        user.setRole(Role.PARTICIPANT);

        userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(1L);
        userResponseDTO.setFullName("John Doe");
        userResponseDTO.setEmail("john@example.com");
        userResponseDTO.setRole(Role.PARTICIPANT);
    }

    // ================= Landing Pages =================
    @Test
    void testLandingPage() {
        String view = controller.landingPage(model);
        assertEquals("index", view);
        verify(model).addAttribute(eq("signupDTO"), any(UserSignupDTO.class));
        verify(model).addAttribute(eq("loginDTO"), any(UserLoginDTO.class));
    }

    @Test
    void testLoginPage() {
        String view = controller.loginPage(model);
        assertEquals("login", view);
        verify(model).addAttribute(eq("loginDTO"), any(UserLoginDTO.class));
    }

    @Test
    void testSignupPage() {
        String view = controller.signupPage(model);
        assertEquals("signup", view);
        verify(model).addAttribute(eq("signupDTO"), any(UserSignupDTO.class));
    }

    // ================= Signup =================
    @Test
    void testSignup_Success() {
        when(userService.existsByEmail(signupDTO.getEmail())).thenReturn(false);
        when(userService.registerUser(signupDTO)).thenReturn(userResponseDTO);

        String view = controller.signup(signupDTO, redirectAttributes);

        assertEquals("redirect:/login", view);
        verify(redirectAttributes).addFlashAttribute("signupMessage", "Registration successful! Please login.");
    }

    @Test
    void testSignup_EmailExists() {
        when(userService.existsByEmail(signupDTO.getEmail())).thenReturn(true);

        String view = controller.signup(signupDTO, redirectAttributes);

        assertEquals("redirect:/signup", view);
        verify(redirectAttributes).addFlashAttribute("signupError", "Email is already registered!");
    }

    @Test
    void testSignup_InvalidEmail() {
        signupDTO.setEmail("invalid-email");

        String view = controller.signup(signupDTO, redirectAttributes);

        assertEquals("redirect:/signup", view);
        verify(redirectAttributes).addFlashAttribute("signupError", "Invalid email format!");
    }

    // ================= Login =================
    @Test
    void testLogin_Participant() {
        when(userService.Userlogin(loginDTO)).thenReturn(user);
        when(userService.getUserByEmail(loginDTO.getEmail())).thenReturn(userResponseDTO);

        String view = controller.login(loginDTO, model, session);

        assertEquals("redirect:/participant/dashboard", view);
        verify(session).setAttribute("userId", 1L);
        verify(session).setAttribute("role", "PARTICIPANT");
        verify(session).setAttribute("userName", "John Doe");
    }

    @Test
    void testLogin_Admin() {
        userResponseDTO.setRole(Role.ADMIN);
        when(userService.Userlogin(loginDTO)).thenReturn(user);
        when(userService.getUserByEmail(loginDTO.getEmail())).thenReturn(userResponseDTO);

        String view = controller.login(loginDTO, model, session);

        assertEquals("redirect:/admin/dashboard", view);
        verify(session).setAttribute("role", "ADMIN");
    }

    @Test
    void testLogin_Exception() {
        when(userService.Userlogin(loginDTO)).thenThrow(new RuntimeException("Invalid credentials"));

        String view = controller.login(loginDTO, model, session);

        assertEquals("login", view);
        verify(model).addAttribute("loginError", "Invalid credentials");
    }

    // ================= Logout =================
    @Test
    void testLogout() {
        String view = controller.logout(session);

        assertEquals("redirect:/login", view);
        verify(session).invalidate();
    }

    // ================= Profile =================
    @Test
    void testProfile() {
        when(userService.myProfile(1L)).thenReturn(userResponseDTO);

        ResponseEntity<UserResponseDTO> response = controller.profile(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(userResponseDTO, response.getBody());
    }
}
