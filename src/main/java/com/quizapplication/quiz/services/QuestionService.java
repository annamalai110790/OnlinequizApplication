package com.quizapplication.quiz.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quizapplication.quiz.dto.QuestionRequestDTO;
import com.quizapplication.quiz.dto.QuestionResponseDTO;
import com.quizapplication.quiz.entity.Option;
import com.quizapplication.quiz.entity.Question;
import com.quizapplication.quiz.repositories.OptionRepository;
import com.quizapplication.quiz.repositories.QuestionRepository;

@Service
public class QuestionService {

        @Autowired
        private QuestionRepository questionRepository;

        @Autowired
        private OptionRepository optionRepository;

        public QuestionResponseDTO updateQuestion(Long id, QuestionRequestDTO dto) {

                // 1. Fetch the question
                Question q = questionRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Question not found"));

                // 2. Update fields
                q.setQuestion(dto.getQuestion());
                q.setOptionA(dto.getOptionA());
                q.setOptionB(dto.getOptionB());
                q.setOptionC(dto.getOptionC());
                q.setOptionD(dto.getOptionD());
                q.setCorrectAnswer(dto.getCorrectAnswer());

                // 3. Save update
                Question updated = questionRepository.save(q);

                // 4. Return response
                return new QuestionResponseDTO(
                                updated.getId(),
                                updated.getQuestion(),
                                updated.getOptionA(),
                                updated.getOptionB(),
                                updated.getOptionC(),
                                updated.getOptionD(),
                                updated.getCorrectAnswer());
        }

        public void deleteQuestion(Long id) {
                Question q = questionRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
                // delete options first
                List<Option> opts = optionRepository.findByQuestionId(q.getId());
                optionRepository.deleteAll(opts);
                questionRepository.delete(q);
        }

        public List<Question> getAllQuestions() {
                return questionRepository.findAll();
        }

}
