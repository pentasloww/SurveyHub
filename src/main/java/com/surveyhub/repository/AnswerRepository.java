package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Answer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class AnswerRepository {

    public Answer save(Answer answer)
            throws SQLException {

        String sql = """
                INSERT INTO answers
                (response_id, question_id, option_id, answer_text)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, answer.getResponseId());
            statement.setLong(2, answer.getQuestionId());

            if (answer.getOptionId() != null) {
                statement.setLong(3, answer.getOptionId());
            } else {
                statement.setNull(3, Types.BIGINT);
            }

            statement.setString(4, answer.getAnswerText());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    answer.setId(resultSet.getLong("id"));
                }
            }
        }

        return answer;
    }
}