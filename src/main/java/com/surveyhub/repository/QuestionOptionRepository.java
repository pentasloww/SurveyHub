package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.QuestionOption;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuestionOptionRepository {

    public QuestionOption save(QuestionOption option)
            throws SQLException {

        String sql = """
                INSERT INTO question_options
                (question_id, option_text, position, is_correct)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, option.getQuestionId());
            statement.setString(2, option.getOptionText());
            statement.setInt(3, option.getPosition());
            statement.setBoolean(4, option.isCorrect());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    option.setId(resultSet.getLong("id"));
                }
            }
        }

        return option;
    }

    public List<QuestionOption> findByQuestionId(Long questionId)
            throws SQLException {

        String sql = """
                SELECT id, question_id, option_text, position, is_correct
                FROM question_options
                WHERE question_id = ?
                ORDER BY position ASC
                """;

        List<QuestionOption> options = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    options.add(mapOption(resultSet));
                }
            }
        }

        return options;
    }

    public Optional<QuestionOption> findById(Long id)
            throws SQLException {

        String sql = """
                SELECT id, question_id, option_text, position, is_correct
                FROM question_options
                WHERE id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapOption(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(QuestionOption option)
            throws SQLException {

        String sql = """
                UPDATE question_options
                SET option_text = ?, is_correct = ?
                WHERE id = ? AND question_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, option.getOptionText());
            statement.setBoolean(2, option.isCorrect());
            statement.setLong(3, option.getId());
            statement.setLong(4, option.getQuestionId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Long optionId, Long questionId)
            throws SQLException {

        String sql = """
                DELETE FROM question_options
                WHERE id = ? AND question_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, optionId);
            statement.setLong(2, questionId);

            return statement.executeUpdate() > 0;
        }
    }

    private QuestionOption mapOption(ResultSet resultSet)
            throws SQLException {

        QuestionOption option = new QuestionOption();

        option.setId(resultSet.getLong("id"));
        option.setQuestionId(resultSet.getLong("question_id"));
        option.setOptionText(resultSet.getString("option_text"));
        option.setPosition(resultSet.getInt("position"));
        option.setCorrect(resultSet.getBoolean("is_correct"));

        return option;
    }
}
