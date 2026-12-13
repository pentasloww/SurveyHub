package com.surveyhub.service;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionAudio;
import com.surveyhub.repository.QuestionAudioRepository;
import com.surveyhub.repository.QuestionEditorRepository;
import com.surveyhub.util.AudioValidator;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class QuestionAudioService {
    private final QuestionAudioRepository audioRepository = new QuestionAudioRepository();
    private final QuestionEditorRepository editorRepository = new QuestionEditorRepository();

    public void saveAudio(Long userId, Long surveyId, Long questionId, String fileName,
                          String contentType, byte[] data) throws SQLException {
        AudioValidator.validate(fileName, contentType, data);
        changeAudio(userId, surveyId, questionId, new QuestionAudio(questionId, fileName, contentType, data));
    }

    public void deleteAudio(Long userId, Long surveyId, Long questionId) throws SQLException {
        changeAudio(userId, surveyId, questionId, null);
    }

    public Optional<QuestionAudio> getOwnerAudio(Long userId, Long surveyId, Long questionId) throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            return audioRepository.findForOwner(connection, userId, surveyId, questionId);
        }
    }

    public Optional<QuestionAudio> getPublicAudio(String token, Long questionId) throws SQLException {
        validateIds(questionId);
        if (token == null || !token.matches("[a-fA-F0-9]{32}")) {
            throw new ValidationException("Invalid survey token");
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            return audioRepository.findForPublic(connection, token, questionId);
        }
    }

    private void changeAudio(Long userId, Long surveyId, Long questionId, QuestionAudio audio) throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                editorRepository.checkEditable(connection, userId, surveyId);
                if (!audioRepository.existsInSurvey(connection, surveyId, questionId)) {
                    throw new SurveyNotFoundException("Question not found");
                }
                if (audio == null) audioRepository.delete(connection, questionId);
                else audioRepository.save(connection, audio);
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
