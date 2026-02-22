package com.quizapplication.quiz.repositorytests;

import com.quizapplication.quiz.entity.Option;
import com.quizapplication.quiz.repositories.OptionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionRepositoryTest {

    @Mock
    private OptionRepository optionRepository;

    private Option option1;
    private Option option2;

    @BeforeEach
    void setup() {
        option1 = new Option();
        option1.setId(1L);
        option1.setOptionText("Option A");
        // or mock a question if needed

        option2 = new Option();
        option2.setId(2L);
        option2.setOptionText("Option B");

    }

    @Test
    void testFindByQuestionId() {
        when(optionRepository.findByQuestionId(1L)).thenReturn(Arrays.asList(option1, option2));

        List<Option> options = optionRepository.findByQuestionId(1L);

        assertEquals(2, options.size());
        assertEquals("Option A", options.get(0).getOptionText());
        assertEquals("Option B", options.get(1).getOptionText());

        verify(optionRepository, times(1)).findByQuestionId(1L);
    }

    @Test
    void testFindById() {
        when(optionRepository.findById(1L)).thenReturn(Optional.of(option1));

        Optional<Option> optionOpt = optionRepository.findById(1L);

        assertTrue(optionOpt.isPresent());
        assertEquals("Option A", optionOpt.get().getOptionText());

        verify(optionRepository, times(1)).findById(1L);
    }

    @Test
    void testFindAll() {
        when(optionRepository.findAll()).thenReturn(Arrays.asList(option1, option2));

        List<Option> options = optionRepository.findAll();

        assertEquals(2, options.size());
        verify(optionRepository, times(1)).findAll();
    }
}
