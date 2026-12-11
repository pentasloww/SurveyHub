package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Question;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class QuestionRepository {

    public Question save(Question question) throws SQLException {
        String sql = """
                INSERT INTO questions
                (survey_id, question_text, question_type,
                 required, position)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, question.getSurveyId());
            statement.setString(2, question.getQuestionText());
            statement.setString(3,
                    question.getQuestionType().name());
            statement.setBoolean(4, question.isRequired());
            statement.setInt(5, question.getPosition());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    question.setId(resultSet.getLong("id"));
                }
            }
        }

        return question;
    }
}