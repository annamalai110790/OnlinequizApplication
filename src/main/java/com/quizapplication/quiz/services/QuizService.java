package com.quizapplication.quiz.services;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quizapplication.quiz.dto.AttemptDTO;
import com.quizapplication.quiz.dto.QuestionResponseDTO;
import com.quizapplication.quiz.dto.QuestionResultDTO;
import com.quizapplication.quiz.dto.QuizDTO;
import com.quizapplication.quiz.dto.QuizResultResponseDTO;
import com.quizapplication.quiz.dto.QuizSubmissionDTO;
import com.quizapplication.quiz.dto.UserAnswerDTO;
import com.quizapplication.quiz.entity.Attempt;
import com.quizapplication.quiz.entity.Question;
import com.quizapplication.quiz.entity.Quiz;
import com.quizapplication.quiz.entity.Role;
import com.quizapplication.quiz.entity.User;
import com.quizapplication.quiz.repositories.AttemptRepository;
import com.quizapplication.quiz.repositories.QuestionRepository;
import com.quizapplication.quiz.repositories.QuizRepository;
import com.quizapplication.quiz.repositories.UserRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AttemptRepository attemptRepository;

    public Quiz addQuizWithQuestions(QuizDTO quizDTO) {

        // ✅ Step 1: Validate Quiz-level fields
        if (quizDTO.getTitle() == null || quizDTO.getTitle().isBlank()) {
            throw new IllegalArgumentException("Quiz title cannot be blank.");
        }

        if (quizDTO.getCategory() == null || quizDTO.getCategory().isBlank()) {
            throw new IllegalArgumentException("Quiz must have a category.");
        }

        // ✅ Minimum questions validation
        if (quizDTO.getQuestions() == null || quizDTO.getQuestions().size() < 10) {
            throw new IllegalArgumentException(
                    "You must add at least 10 questions. Currently, you have only "
                            + (quizDTO.getQuestions() == null ? 0 : quizDTO.getQuestions().size())
                            + " question(s).");
        }

        // ✅ Step 2: Validate adminId exists (if needed, fetch user)
        if (quizDTO.getAdminId() == null) {
            throw new IllegalArgumentException("Admin ID is required to create a quiz.");
        }
        // Optional: Check if user exists and has ADMIN role
        User admin = userRepository.findById(quizDTO.getAdminId())
                .orElseThrow(() -> new RuntimeException("Admin not found with ID: " + quizDTO.getAdminId()));

        if (!"ADMIN".equalsIgnoreCase(admin.getRole().name())) {
            throw new RuntimeException("Access denied! Only ADMIN users can create quizzes.");
        }

        Quiz quiz = new Quiz();
        quiz.setTitle(quizDTO.getTitle());
        quiz.setCategory(quizDTO.getCategory());
        quiz.setDescription(quizDTO.getDescription());
        quiz.setTimeLimit(quizDTO.getTimeLimit());

        quiz.setCreatedBy(quizDTO.getAdminId());
        // Create list
        List<Question> questionList = new ArrayList<>();

        for (int i = 0; i < quizDTO.getQuestions().size(); i++) {
            QuestionResponseDTO qdto = quizDTO.getQuestions().get(i);
            String questionPrefix = "Question " + (i + 1) + ": ";

            if (qdto.getQuestion() == null || qdto.getQuestion().isBlank()) {
                throw new IllegalArgumentException(questionPrefix + "Question text cannot be blank.");
            }
            if (qdto.getOptionA() == null || qdto.getOptionA().isBlank()) {
                throw new IllegalArgumentException(questionPrefix + "Option A cannot be blank.");
            }
            if (qdto.getOptionB() == null || qdto.getOptionB().isBlank()) {
                throw new IllegalArgumentException(questionPrefix + "Option B cannot be blank.");
            }
            if (qdto.getOptionC() == null || qdto.getOptionC().isBlank()) {
                throw new IllegalArgumentException(questionPrefix + "Option C cannot be blank.");
            }
            if (qdto.getOptionD() == null || qdto.getOptionD().isBlank()) {
                throw new IllegalArgumentException(questionPrefix + "Option D cannot be blank.");
            }
            if (qdto.getCorrectAnswer() == null || qdto.getCorrectAnswer().isBlank()) {
                throw new IllegalArgumentException(questionPrefix + "A correct answer must be selected.");
            }

            String correct = qdto.getCorrectAnswer().toUpperCase();
            if (!("A".equals(correct) || "B".equals(correct) || "C".equals(correct) || "D".equals(correct))) {
                throw new IllegalArgumentException(questionPrefix + "Correct answer must be A, B, C, or D.");
            }

            Question question = new Question();
            question.setQuestion(qdto.getQuestion());
            question.setOptionA(qdto.getOptionA());
            question.setOptionB(qdto.getOptionB());
            question.setOptionC(qdto.getOptionC());
            question.setOptionD(qdto.getOptionD());
            question.setCorrectAnswer(qdto.getCorrectAnswer());

            // Link quiz
            question.setQuiz(quiz);

            questionList.add(question);
        }

        // Set questions to quiz (IMPORTANT)
        quiz.setQuestions(questionList);

        return quizRepository.save(quiz);
    }

    public List<QuizDTO> getAllQuizzes(Role role) {

        List<Quiz> quizzes = quizRepository.findAll();

        return quizzes.stream().map(quiz -> {

            // Load questions manually (IMPORTANT)
            List<Question> questions = questionRepository.findByQuizId(quiz.getId());

            // Convert Question → QuestionDTO
            List<QuestionResponseDTO> questionDTOs = questions.stream().map(q -> {
                QuestionResponseDTO dto = new QuestionResponseDTO();
                dto.setId(q.getId());
                dto.setQuestion(q.getQuestion());
                dto.setOptionA(q.getOptionA());
                dto.setOptionB(q.getOptionB());
                dto.setOptionC(q.getOptionC());
                dto.setOptionD(q.getOptionD());

                // ADMIN sees correct answer, PARTICIPANT does not
                dto.setCorrectAnswer(role == Role.ADMIN ? q.getCorrectAnswer() : null);

                return dto;
            }).collect(Collectors.toList());

            return new QuizDTO(
                    quiz.getId(),
                    quiz.getTitle(),
                    quiz.getCategory(),
                    quiz.getDescription(),
                    quiz.getTimeLimit(),
                    questionDTOs,
                    quiz.getCreatedBy());

        }).collect(Collectors.toList());
    }

    // Get Quiz by ID
    public Quiz getQuizById(Long id) {
        return quizRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Quiz not found"));
    }

    // UpdateQuiz Working
    public Quiz updateQuizWithQuestions(Long quizId, QuizDTO quizDTO) {

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        if (quizDTO.getTitle() != null)
            quiz.setTitle(quizDTO.getTitle());

        if (quizDTO.getCategory() != null)
            quiz.setCategory(quizDTO.getCategory());

        if (quizDTO.getDescription() != null)
            quiz.setDescription(quizDTO.getDescription());

        if (quizDTO.getTimeLimit() != 0)
            quiz.setTimeLimit(quizDTO.getTimeLimit());

        if (quizDTO.getQuestions() != null) {

            quiz.getQuestions().clear();

            for (QuestionResponseDTO qDto : quizDTO.getQuestions()) {

                Question q = new Question();
                q.setQuestion(qDto.getQuestion());
                q.setOptionA(qDto.getOptionA());
                q.setOptionB(qDto.getOptionB());
                q.setOptionC(qDto.getOptionC());
                q.setOptionD(qDto.getOptionD());
                q.setCorrectAnswer(qDto.getCorrectAnswer());
                q.setQuiz(quiz);

                quiz.getQuestions().add(q);
            }
        }

        return quizRepository.save(quiz);
    }

    @Transactional
    public void deleteQuiz(Long id) {

        // Step 1: Delete attempts first
        attemptRepository.deleteAllByQuizId(id);

        // Step 2: Delete quiz
        quizRepository.deleteById(id);
    }

    public List<Quiz> getQuizzesByCategory(String category) {
        return quizRepository.findByCategoryIgnoreCase(category);
    }

    public QuizDTO getQuizWithQuestions(Long quizId, Long userId) {

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        boolean isAdmin = user.getRole() == Role.ADMIN;

        List<QuestionResponseDTO> qdto = quiz.getQuestions().stream().map(q -> {
            QuestionResponseDTO qr = new QuestionResponseDTO();
            qr.setId(q.getId());
            qr.setQuestion(q.getQuestion());
            qr.setOptionA(q.getOptionA());
            qr.setOptionB(q.getOptionB());
            qr.setOptionC(q.getOptionC());
            qr.setOptionD(q.getOptionD());

            // 🚀 Hide answer if not admin
            if (isAdmin) {
                qr.setCorrectAnswer(q.getCorrectAnswer());
            } else {
                qr.setCorrectAnswer(null); // hide for participants
            }

            return qr;
        }).collect(Collectors.toList());

        return new QuizDTO(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getCategory(),
                quiz.getDescription(),
                quiz.getTimeLimit(),
                qdto,
                quiz.getCreatedBy());
    }

    // Submit quiz and calculate score
    @Transactional
    public QuizResultResponseDTO submitQuiz(QuizSubmissionDTO dto) {

        // 1️⃣ Validate user
        if (dto.getUserId() == null)
            throw new IllegalArgumentException("User ID cannot be null");
        User user = userService.getUserById(dto.getUserId());
        if (user == null)
            throw new IllegalArgumentException("User not found");
        if (!Role.PARTICIPANT.equals(user.getRole()))
            throw new IllegalArgumentException("Only participants can submit quizzes");

        // 2️⃣ Validate quiz
        if (dto.getQuizId() == null)
            throw new IllegalArgumentException("Quiz ID cannot be null");
        Quiz quiz = getQuizById(dto.getQuizId());
        if (quiz == null)
            throw new IllegalArgumentException("Quiz not found");

        // 3️⃣ Validate answers
        if (dto.getAnswers() == null || dto.getAnswers().isEmpty())
            throw new IllegalArgumentException("Answers cannot be empty");

        // 4️⃣ Calculate score and create question results
        List<QuestionResultDTO> questionResults = new ArrayList<>();
        Map<Long, String> correctAnswers = quiz.getQuestions()
                .stream()
                .collect(Collectors.toMap(Question::getId, Question::getCorrectAnswer));

        int score = 0;
        for (UserAnswerDTO answer : dto.getAnswers()) {
            String correct = correctAnswers.get(answer.getQuestionId());
            if (correct != null && correct.equalsIgnoreCase(answer.getSelectedOption())) {
                score++;
            }

            Question question = quiz.getQuestions().stream()
                    .filter(q -> q.getId().equals(answer.getQuestionId()))
                    .findFirst().orElse(null);

            if (question != null) {
                questionResults.add(new QuestionResultDTO(
                        question.getId(),
                        question.getQuestion(),
                        answer.getSelectedOption(),
                        question.getCorrectAnswer()));
            }
        }

        // 5️⃣ Save attempt
        Attempt attempt = Attempt.builder()
                .userId(dto.getUserId())
                .quizId(dto.getQuizId())
                .score(score)
                .startedAt(Instant.now())
                .finishedAt(Instant.now())
                .build();
        attemptRepository.save(attempt);

        // 6️⃣ Get past attempts — REPLACE THIS BLOCK
        List<AttemptDTO> pastAttempts = attemptRepository
                .findByUserIdAndQuizIdOrderByStartedAtDesc(dto.getUserId(), dto.getQuizId())
                .stream()
                .map(a -> {
                    LocalDateTime finishedTime = (a.getFinishedAt() != null)
                            ? a.getFinishedAt().atZone(ZoneId.systemDefault()).toLocalDateTime()
                            : null;
                    return new AttemptDTO(a.getScore(), quiz.getQuestions().size(), finishedTime);
                })
                .collect(Collectors.toList());

        // 7️⃣ Return result
        return new QuizResultResponseDTO(
                score,
                quiz.getQuestions().size(),
                "Quiz submitted successfully!",
                pastAttempts,
                questionResults);
    }

    public List<QuizDTO> getQuizzesByAdmin(Long adminId) {
        List<Quiz> quizzes = quizRepository.findByCreatedBy(adminId);

        return quizzes.stream().map(quiz -> {
            List<QuestionResponseDTO> questionDTOs = quiz.getQuestions().stream()
                    .map(q -> new QuestionResponseDTO(
                            q.getId(),
                            q.getQuestion(),
                            q.getOptionA(),
                            q.getOptionB(),
                            q.getOptionC(),
                            q.getOptionD(),
                            q.getCorrectAnswer()))
                    .collect(Collectors.toList());

            return new QuizDTO(
                    quiz.getId(),
                    quiz.getTitle(),
                    quiz.getCategory(),
                    quiz.getDescription(),
                    quiz.getTimeLimit(),
                    questionDTOs,
                    quiz.getCreatedBy());
        }).collect(Collectors.toList());
    }

}