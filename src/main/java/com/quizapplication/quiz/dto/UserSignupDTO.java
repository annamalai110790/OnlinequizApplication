package com.quizapplication.quiz.dto;

import com.quizapplication.quiz.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSignupDTO {

    private String fullName;
    private String email;
    private String password;
    private Role role;

}
