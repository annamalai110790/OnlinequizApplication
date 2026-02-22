package com.quizapplication.quiz.repositorytests;

import com.quizapplication.quiz.entity.Role;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.repositories.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryTest {

    @Mock
    private UserRepository userRepository;

    private User adminUser;
    private User participantUser;

    @BeforeEach
    void setup() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setFullName("Admin User");
        adminUser.setEmail("admin@example.com");
        adminUser.setRole(Role.ADMIN);

        participantUser = new User();
        participantUser.setId(2L);
        participantUser.setFullName("Participant User");
        participantUser.setEmail("participant@example.com");
        participantUser.setRole(Role.PARTICIPANT);
    }

    @Test
    void testFindByEmail() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(adminUser));

        Optional<User> found = userRepository.findByEmail("admin@example.com");

        assertTrue(found.isPresent());
        assertEquals("Admin User", found.get().getFullName());
        verify(userRepository, times(1)).findByEmail("admin@example.com");
    }

    @Test
    void testExistsByEmail() {
        when(userRepository.existsByEmail("participant@example.com")).thenReturn(true);

        boolean exists = userRepository.existsByEmail("participant@example.com");

        assertTrue(exists);
        verify(userRepository, times(1)).existsByEmail("participant@example.com");
    }

}
