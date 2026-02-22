package com.quizapplication.quiz.servicetests;

import com.quizapplication.quiz.dto.QuestionRequestDTO;
import com.quizapplication.quiz.dto.QuestionResponseDTO;
import com.quizapplication.quiz.entity.Option;
import com.quizapplication.quiz.entity.Question;
import com.quizapplication.quiz.repositories.OptionRepository;
import com.quizapplication.quiz.repositories.QuestionRepository;
import com.quizapplication.quiz.services.QuestionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private OptionRepository optionRepository;

    @InjectMocks
    private QuestionService questionService;

    private Question question;
    private QuestionRequestDTO questionRequestDTO;

    @BeforeEach
    void setup() {
        question = new Question();
        question.setId(1L);
        question.setQuestion("What is Java?");
        question.setOptionA("A");
        question.setOptionB("B");
        question.setOptionC("C");
        question.setOptionD("D");
        question.setCorrectAnswer("A");

        questionRequestDTO = new QuestionRequestDTO();
        questionRequestDTO.setQuestion("Updated Java Question?");
        questionRequestDTO.setOptionA("Option A");
        questionRequestDTO.setOptionB("Option B");
        questionRequestDTO.setOptionC("Option C");
        questionRequestDTO.setOptionD("Option D");
        questionRequestDTO.setCorrectAnswer("B");
    }

    @Test
    void testUpdateQuestion_Success() {
        when(questionRepository.findById(1L)).thenReturn(Optional.of(question));
        when(questionRepository.save(any(Question.class))).thenAnswer(i -> i.getArgument(0));

        QuestionResponseDTO updated = questionService.updateQuestion(1L, questionRequestDTO);

        assertNotNull(updated);
        assertEquals("Updated Java Question?", updated.getQuestion());
        assertEquals("B", updated.getCorrectAnswer());
        verify(questionRepository, times(1)).save(question);
    }

    @Test
    void testUpdateQuestion_NotFound() {
        when(questionRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            questionService.updateQuestion(1L, questionRequestDTO);
        });

        assertEquals("Question not found", exception.getMessage());
    }

    @Test
    void testDeleteQuestion_Success() {
        Option opt1 = new Option();
        opt1.setId(1L);
        opt1.setOptionText("Option 1");

        when(questionRepository.findById(1L)).thenReturn(Optional.of(question));
        when(optionRepository.findByQuestionId(1L)).thenReturn(Collections.singletonList(opt1));

        questionService.deleteQuestion(1L);

        verify(optionRepository, times(1)).deleteAll(Collections.singletonList(opt1));
        verify(questionRepository, times(1)).delete(question);
    }

    @Test
    void testDeleteQuestion_NotFound() {
        when(questionRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            questionService.deleteQuestion(1L);
        });

        assertEquals("Question not found", exception.getMessage());
    }

    @Test
    void testGetAllQuestions() {
        Question q2 = new Question();
        q2.setId(2L);
        q2.setQuestion("Another question?");
        when(questionRepository.findAll()).thenReturn(Arrays.asList(question, q2));

        List<Question> questions = questionService.getAllQuestions();

        assertEquals(2, questions.size());
        assertEquals("What is Java?", questions.get(0).getQuestion());
        assertEquals("Another question?", questions.get(1).getQuestion());
    }
}
