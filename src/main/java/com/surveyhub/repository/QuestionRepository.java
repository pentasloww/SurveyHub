package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Question;
import com.surveyhub.model.QuestionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuestionRepository {

    public Question save(Question question) throws SQLException {
        String sql = """
                INSERT INTO questions
                (survey_id, question_text, question_type,
                 required, position, points, explanation)
                VALUES (?, ?, ?, ?, ?, ?, ?)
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
            statement.setInt(6, question.getPoints());
            statement.setString(7, question.getExplanation());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    question.setId(resultSet.getLong("id"));
                }
            }
        }

        return question;
    }

    public List<Question> findBySurveyId(Long surveyId)
            throws SQLException {

        String sql = """
                SELECT id, survey_id, question_text,
                       question_type, required, position, points, explanation
                FROM questions
                WHERE survey_id = ?
                ORDER BY position ASC
                """;

        List<Question> questions = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    questions.add(mapQuestion(resultSet));
                }
            }
        }

        return questions;
    }

    public Optional<Question> findById(Long id)
            throws SQLException {

        String sql = """
                SELECT id, survey_id, question_text,
                       question_type, required, position, points, explanation
                FROM questions
                WHERE id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapQuestion(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(Question question)
            throws SQLException {

        String sql = """
                UPDATE questions
                SET question_text = ?,
                    question_type = ?,
                    required = ?,
                    points = ?,
                    explanation = ?
                WHERE id = ? AND survey_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, question.getQuestionText());
            statement.setString(2,
                    question.getQuestionType().name());
            statement.setBoolean(3, question.isRequired());
            statement.setInt(4, question.getPoints());
            statement.setString(5, question.getExplanation());
            statement.setLong(6, question.getId());
            statement.setLong(7, question.getSurveyId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Long questionId, Long surveyId)
            throws SQLException {

        String sql = """
                DELETE FROM questions
                WHERE id = ? AND survey_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);
            statement.setLong(2, surveyId);

            return statement.executeUpdate() > 0;
        }
    }

    private Question mapQuestion(ResultSet resultSet)
            throws SQLException {

        Question question = new Question();

        question.setId(resultSet.getLong("id"));
        question.setSurveyId(resultSet.getLong("survey_id"));
        question.setQuestionText(
                resultSet.getString("question_text")
        );
        question.setQuestionType(
                QuestionType.valueOf(
                        resultSet.getString("question_type")
                )
        );
        question.setRequired(resultSet.getBoolean("required"));
        question.setPosition(resultSet.getInt("position"));
        question.setPoints(resultSet.getInt("points"));
        question.setExplanation(resultSet.getString("explanation"));

        return question;
    }
}
