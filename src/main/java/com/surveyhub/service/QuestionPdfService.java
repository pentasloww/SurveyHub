package com.surveyhub.service;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionPdf;
import com.surveyhub.repository.QuestionEditorRepository;
import com.surveyhub.repository.QuestionPdfRepository;
import com.surveyhub.repository.QuestionPdfRepository.PdfInfo;
import com.surveyhub.util.PdfValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class QuestionPdfService {

    private final QuestionPdfRepository pdfRepository = new QuestionPdfRepository();
    private final QuestionEditorRepository editorRepository = new QuestionEditorRepository();

    public void savePdf(Long userId, Long surveyId, Long questionId, String fileName,
                        String contentType, byte[] data) throws SQLException {
        PdfValidator.validate(fileName, contentType, data);
        changePdf(userId, surveyId, questionId, new QuestionPdf(questionId, fileName, data));
    }

    public void deletePdf(Long userId, Long surveyId, Long questionId) throws SQLException {
        changePdf(userId, surveyId, questionId, null);
    }

    public Optional<QuestionPdf> getOwnerPdf(Long userId, Long surveyId, Long questionId)
            throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            return pdfRepository.findForOwner(connection, userId, surveyId, questionId);
        }
    }

    public Optional<PdfInfo> getOwnerInfo(Long userId, Long surveyId, Long questionId)
            throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            return pdfRepository.findOwnerInfo(connection, userId, surveyId, questionId);
        }
    }

    public Optional<QuestionPdf> getPublicPdf(String token, Long questionId) throws SQLException {
        validatePublicRequest(token, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            return pdfRepository.findForPublic(connection, token, questionId);
        }
    }

    public Optional<PdfInfo> getPublicInfo(String token, Long questionId) throws SQLException {
        validatePublicRequest(token, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            return pdfRepository.findPublicInfo(connection, token, questionId);
        }
    }

    private void changePdf(Long userId, Long surveyId, Long questionId, QuestionPdf pdf)
            throws SQLException {
        validateIds(userId, surveyId, questionId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                editorRepository.checkEditable(connection, userId, surveyId);
                if (!pdfRepository.existsInSurvey(connection, surveyId, questionId)) {
                    throw new SurveyNotFoundException("Question not found");
                }
                if (pdf == null) {
                    pdfRepository.delete(connection, questionId);
                } else {
                    pdfRepository.save(connection, pdf);
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    private void validatePublicRequest(String token, Long questionId) {
        validateIds(questionId);
        if (token == null || !token.matches("[a-fA-F0-9]{32}")) {
            throw new ValidationException("Invalid survey token");
        }
    }

    private void validateIds(Long... ids) {
        for (Long id : ids) {
            if (id == null || id <= 0) {
                throw new ValidationException("Invalid ID");
            }
        }
    }
}
