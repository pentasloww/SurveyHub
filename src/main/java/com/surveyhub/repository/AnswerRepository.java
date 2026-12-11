package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Answer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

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

    public List<Answer> findByResponseId(Long responseId)
            throws SQLException {

        String sql = """
                SELECT id, response_id, question_id,
                       option_id, answer_text
                FROM answers
                WHERE response_id = ?
                ORDER BY id ASC
                """;

        List<Answer> answers = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, responseId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    answers.add(mapAnswer(resultSet));
                }
            }
        }

        return answers;
    }

    public List<Answer> findByQuestionId(Long questionId)
            throws SQLException {

        String sql = """
                SELECT id, response_id, question_id,
                       option_id, answer_text
                FROM answers
                WHERE question_id = ?
                ORDER BY id ASC
                """;

        List<Answer> answers = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    answers.add(mapAnswer(resultSet));
                }
            }
        }

        return answers;
    }

    public long countByOptionId(Long optionId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM answers
                WHERE option_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, optionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        }

        return 0;
    }

    private Answer mapAnswer(ResultSet resultSet)
            throws SQLException {

        Answer answer = new Answer();

        answer.setId(resultSet.getLong("id"));
        answer.setResponseId(resultSet.getLong("response_id"));
        answer.setQuestionId(resultSet.getLong("question_id"));

        answer.setOptionId(
                resultSet.getObject("option_id", Long.class)
        );

        answer.setAnswerText(
                resultSet.getString("answer_text")
        );

        return answer;
    }
}