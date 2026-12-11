package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.QuestionOption;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class QuestionOptionRepository {

    public QuestionOption save(QuestionOption option)
            throws SQLException {

        String sql = """
                INSERT INTO question_options
                (question_id, option_text, position)
                VALUES (?, ?, ?)
                RETURNING id
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, option.getQuestionId());
            statement.setString(2, option.getOptionText());
            statement.setInt(3, option.getPosition());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    option.setId(resultSet.getLong("id"));
                }
            }
        }

        return option;
    }
}