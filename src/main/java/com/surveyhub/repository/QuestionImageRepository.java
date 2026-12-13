package com.surveyhub.repository;

import com.surveyhub.model.QuestionImage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class QuestionImageRepository {

    public void save(
            Connection connection,
            QuestionImage image
    ) throws SQLException {

        String sql = """
                INSERT INTO question_images (
                    question_id,
                    file_name,
                    content_type,
                    image_data
                )
                VALUES (?, ?, ?, ?)
                ON CONFLICT (question_id)
                DO UPDATE SET
                    file_name = EXCLUDED.file_name,
                    content_type = EXCLUDED.content_type,
                    image_data = EXCLUDED.image_data,
                    created_at = CURRENT_TIMESTAMP
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, image.questionId());
            statement.setString(2, image.fileName());
            statement.setString(3, image.contentType());
            statement.setBytes(4, image.imageData());

            statement.executeUpdate();
        }
    }

    public Optional<QuestionImage> findByQuestionId(
            Connection connection,
            Long questionId
    ) throws SQLException {

        String sql = """
                SELECT question_id,
                       file_name,
                       content_type,
                       image_data
                FROM question_images
                WHERE question_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);

            return readImage(statement);
        }
    }

    public boolean delete(
            Connection connection,
            Long questionId
    ) throws SQLException {

        String sql = """
                DELETE FROM question_images
                WHERE question_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsInSurvey(
            Connection connection,
            Long surveyId,
            Long questionId
    ) throws SQLException {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM questions
                    WHERE id = ? AND survey_id = ?
                )
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);
            statement.setLong(2, surveyId);

            try (ResultSet result = statement.executeQuery()) {

                return result.next()
                        && result.getBoolean(1);
            }
        }
    }

    public Optional<QuestionImage> findForOwner(
            Connection connection,
            Long userId,
            Long surveyId,
            Long questionId
    ) throws SQLException {

        String sql = """
                SELECT i.question_id,
                       i.file_name,
                       i.content_type,
                       i.image_data
                FROM question_images i
                JOIN questions q ON q.id = i.question_id
                JOIN surveys s ON s.id = q.survey_id
                WHERE s.user_id = ?
                  AND s.id = ?
                  AND q.id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, userId);
            statement.setLong(2, surveyId);
            statement.setLong(3, questionId);

            return readImage(statement);
        }
    }

    public Optional<QuestionImage> findForPublic(
            Connection connection,
            String token,
            Long questionId
    ) throws SQLException {

        String sql = """
                SELECT i.question_id,
                       i.file_name,
                       i.content_type,
                       i.image_data
                FROM question_images i
                JOIN questions q ON q.id = i.question_id
                JOIN surveys s ON s.id = q.survey_id
                WHERE s.share_token = ?
                  AND s.published = TRUE
                  AND q.id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, token);
            statement.setLong(2, questionId);

            return readImage(statement);
        }
    }

    private Optional<QuestionImage> readImage(
            PreparedStatement statement
    ) throws SQLException {

        try (ResultSet result = statement.executeQuery()) {

            if (!result.next()) {
                return Optional.empty();
            }

            return Optional.of(
                    new QuestionImage(
                            result.getLong("question_id"),
                            result.getString("file_name"),
                            result.getString("content_type"),
                            result.getBytes("image_data")
                    )
            );
        }
    }
}