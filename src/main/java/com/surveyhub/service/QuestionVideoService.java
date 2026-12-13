package com.surveyhub.service;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionVideo;
import com.surveyhub.repository.QuestionVideoRepository;
import com.surveyhub.repository.QuestionEditorRepository;
import com.surveyhub.util.VideoValidator;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class QuestionVideoService {
    private final QuestionVideoRepository videoRepository = new QuestionVideoRepository();
    private final QuestionEditorRepository editorRepository = new QuestionEditorRepository();

    public void saveVideo(Long userId, Long surveyId, Long questionId, String fileName,
                          String contentType, byte[] data) throws SQLException {
        VideoValidator.validate(fileName, contentType, data);
        changeVideo(userId, surveyId, questionId, new QuestionVideo(questionId, fileName, contentType, data));
    }

    public void deleteVideo(Long userId, Long surveyId, Long questionId) throws SQLException {
        changeVideo(userId, surveyId, questionId, null);
    }

    public Optional<QuestionVideo> getOwnerVideo(Long userId, Long surveyId, Long questionId) throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            return videoRepository.findForOwner(connection, userId, surveyId, questionId);
        }
    }

    public Optional<QuestionVideo> getPublicVideo(String token, Long questionId) throws SQLException {
        validateIds(questionId);
        if (token == null || !token.matches("[a-fA-F0-9]{32}")) {
            throw new ValidationException("Invalid survey token");
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            return videoRepository.findForPublic(connection, token, questionId);
        }
    }

    private void changeVideo(Long userId, Long surveyId, Long questionId, QuestionVideo video) throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                editorRepository.checkEditable(connection, userId, surveyId);
                if (!videoRepository.existsInSurvey(connection, surveyId, questionId)) {
                    throw new SurveyNotFoundException("Question not found");
                }
                if (video == null) videoRepository.delete(connection, questionId);
                else videoRepository.save(connection, video);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try { connection.rollback(); } catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                throw e;
            }
        }
    }

    private void validateIds(Long... ids) {
        for (Long id : ids) {
            if (id == null || id <= 0) throw new ValidationException("Invalid ID");
        }
    }
}
