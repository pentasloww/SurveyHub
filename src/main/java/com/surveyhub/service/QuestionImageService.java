package com.surveyhub.service;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionImage;
import com.surveyhub.repository.QuestionEditorRepository;
import com.surveyhub.repository.QuestionImageRepository;
import com.surveyhub.util.ImageValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class QuestionImageService {

    private final QuestionImageRepository imageRepository;
    private final QuestionEditorRepository editorRepository;

    public QuestionImageService() {
        this(
                new QuestionImageRepository(),
                new QuestionEditorRepository()
        );
    }

    public QuestionImageService(
            QuestionImageRepository imageRepository,
            QuestionEditorRepository editorRepository
    ) {
        this.imageRepository = imageRepository;
        this.editorRepository = editorRepository;
    }

    public void saveImage(
            Long userId,
            Long surveyId,
            Long questionId,
            String fileName,
            String contentType,
            byte[] data
    ) throws SQLException {

        validateId(userId, "Invalid user ID");
        validateId(surveyId, "Invalid survey ID");
        validateId(questionId, "Invalid question ID");

        ImageValidator.validate(
                fileName,
                contentType,
                data
        );

        QuestionImage image = new QuestionImage(
                questionId,
                fileName,
                contentType,
                data
        );

        changeImage(
                userId,
                surveyId,
                questionId,
                image
        );
    }

    public void deleteImage(
            Long userId,
            Long surveyId,
            Long questionId
    ) throws SQLException {

        validateId(userId, "Invalid user ID");
        validateId(surveyId, "Invalid survey ID");
        validateId(questionId, "Invalid question ID");

        changeImage(
                userId,
                surveyId,
                questionId,
                null
        );
    }

    public Optional<QuestionImage> getOwnerImage(
            Long userId,
            Long surveyId,
            Long questionId
    ) throws SQLException {

        validateId(userId, "Invalid user ID");
        validateId(surveyId, "Invalid survey ID");
        validateId(questionId, "Invalid question ID");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return imageRepository.findForOwner(
                    connection,
                    userId,
                    surveyId,
                    questionId
            );
        }
    }

    public Optional<QuestionImage> getPublicImage(
            String token,
            Long questionId
    ) throws SQLException {

        validateId(questionId, "Invalid question ID");

        if (token == null
                || !token.matches("[a-fA-F0-9]{32}")) {

            throw new ValidationException(
                    "Invalid survey token"
            );
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return imageRepository.findForPublic(
                    connection,
                    token,
                    questionId
            );
        }
    }

    private void changeImage(
            Long userId,
            Long surveyId,
            Long questionId,
            QuestionImage image
    ) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                editorRepository.checkEditable(
                        connection,
                        userId,
                        surveyId
                );

                if (!imageRepository.existsInSurvey(
                        connection,
                        surveyId,
                        questionId
                )) {

                    throw new SurveyNotFoundException(
                            "Question not found"
                    );
                }

                if (image == null) {

                    imageRepository.delete(
                            connection,
                            questionId
                    );

                } else {

                    imageRepository.save(
                            connection,
                            image
                    );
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

    private void validateId(
            Long id,
            String message
    ) {

        if (id == null || id <= 0) {
            throw new ValidationException(message);
        }
    }
}