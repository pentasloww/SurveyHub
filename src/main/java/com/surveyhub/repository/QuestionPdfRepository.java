package com.surveyhub.repository;

import com.surveyhub.model.QuestionPdf;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class QuestionPdfRepository {

    public record PdfInfo(String fileName, long size) {
    }

    private static final String OWNER_FILTER = """
            FROM question_pdf p
            JOIN questions q ON q.id = p.question_id
            JOIN surveys s ON s.id = q.survey_id
            WHERE s.user_id = ? AND s.id = ? AND q.id = ?
            """;

    private static final String PUBLIC_FILTER = """
            FROM question_pdf p
            JOIN questions q ON q.id = p.question_id
            JOIN surveys s ON s.id = q.survey_id
            WHERE s.share_token = ? AND s.published = TRUE AND q.id = ?
            """;

    public void save(Connection connection, QuestionPdf pdf) throws SQLException {
        String sql = """
                INSERT INTO question_pdf (question_id, file_name, pdf_data)
                VALUES (?, ?, ?)
                ON CONFLICT (question_id) DO UPDATE SET
                    file_name = EXCLUDED.file_name,
                    pdf_data = EXCLUDED.pdf_data,
                    created_at = CURRENT_TIMESTAMP
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, pdf.questionId());
            statement.setString(2, pdf.fileName());
            statement.setBytes(3, pdf.pdfData());
            statement.executeUpdate();
        }
    }

    public void delete(Connection connection, Long questionId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM question_pdf WHERE question_id = ?")) {
            statement.setLong(1, questionId);
            statement.executeUpdate();
        }
    }

    public boolean existsInSurvey(Connection connection, Long surveyId,
                                  Long questionId) throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM questions WHERE id = ? AND survey_id = ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, questionId);
            statement.setLong(2, surveyId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getBoolean(1);
            }
        }
    }

    public Optional<QuestionPdf> findForOwner(Connection connection, Long userId,
                                              Long surveyId, Long questionId) throws SQLException {
        return find(connection, "SELECT p.question_id, p.file_name, p.pdf_data " + OWNER_FILTER,
                QuestionPdfRepository::readPdf, userId, surveyId, questionId);
    }

    public Optional<QuestionPdf> findForPublic(Connection connection, String token,
                                               Long questionId) throws SQLException {
        return find(connection, "SELECT p.question_id, p.file_name, p.pdf_data " + PUBLIC_FILTER,
                QuestionPdfRepository::readPdf, token, questionId);
    }

    public Optional<PdfInfo> findOwnerInfo(Connection connection, Long userId,
                                           Long surveyId, Long questionId) throws SQLException {
        return find(connection, "SELECT p.file_name, octet_length(p.pdf_data) AS size " + OWNER_FILTER,
                QuestionPdfRepository::readInfo, userId, surveyId, questionId);
    }

    public Optional<PdfInfo> findPublicInfo(Connection connection, String token,
                                            Long questionId) throws SQLException {
        return find(connection, "SELECT p.file_name, octet_length(p.pdf_data) AS size " + PUBLIC_FILTER,
                QuestionPdfRepository::readInfo, token, questionId);
    }

    private static QuestionPdf readPdf(ResultSet result) throws SQLException {
        return new QuestionPdf(result.getLong("question_id"), result.getString("file_name"),
                result.getBytes("pdf_data"));
    }

    private static PdfInfo readInfo(ResultSet result) throws SQLException {
        return new PdfInfo(result.getString("file_name"), result.getLong("size"));
    }

    @FunctionalInterface
    private interface RowReader<T> {
        T read(ResultSet result) throws SQLException;
    }

    private <T> Optional<T> find(Connection connection, String sql, RowReader<T> reader,
                                 Object... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(reader.read(result)) : Optional.empty();
            }
        }
    }
}
