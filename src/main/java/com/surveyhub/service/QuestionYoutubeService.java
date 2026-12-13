package com.surveyhub.service;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.repository.QuestionEditorRepository;
import com.surveyhub.repository.QuestionVideoRepository;
import com.surveyhub.repository.QuestionYoutubeRepository;
import com.surveyhub.util.YouTubeValidator;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class QuestionYoutubeService {
    private final QuestionYoutubeRepository repository = new QuestionYoutubeRepository();
    private final QuestionEditorRepository editor = new QuestionEditorRepository();
    private final QuestionVideoRepository questions = new QuestionVideoRepository();

    public void save(Long userId, Long surveyId, Long questionId, String videoId) throws SQLException {
        YouTubeValidator.validate(videoId);
        change(userId, surveyId, questionId, videoId);
    }

    public void delete(Long userId, Long surveyId, Long questionId) throws SQLException {
        change(userId, surveyId, questionId, null);
    }

    public Optional<String> getOwner(Long userId, Long surveyId, Long questionId) throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            return repository.findForOwner(connection, userId, surveyId, questionId);
        }
    }

    public Optional<String> getPublic(String token, Long questionId) throws SQLException {
        validateIds(questionId);
        if (token == null || !token.matches("[a-fA-F0-9]{32}"))
            throw new ValidationException("Invalid survey token");
        try (Connection connection = DatabaseConnection.getConnection()) {
            return repository.findForPublic(connection, token, questionId);
        }
    }

    private void change(Long userId, Long surveyId, Long questionId, String videoId) throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                editor.checkEditable(connection, userId, surveyId);
                if (!questions.existsInSurvey(connection, surveyId, questionId))
                    throw new SurveyNotFoundException("Question not found");
                if (videoId == null) repository.delete(connection, questionId);
                else repository.save(connection, questionId, videoId);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try { connection.rollback(); } catch (SQLException ex) { e.addSuppressed(ex); }
                throw e;
            }
        }
    }

    private void validateIds(Long... ids) {
        for (Long id : ids) if (id == null || id <= 0) throw new ValidationException("Invalid ID");
    }
}
