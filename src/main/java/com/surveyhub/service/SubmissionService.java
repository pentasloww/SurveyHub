package com.surveyhub.service;

import com.surveyhub.dto.SubmissionRequest;
import com.surveyhub.dto.SubmissionResponse;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Response;
import com.surveyhub.repository.SubmissionRepository;

import java.sql.SQLException;

public class SubmissionService {

    private final SubmissionRepository submissionRepository;

    public SubmissionService() {

        this(new SubmissionRepository());
    }

    public SubmissionService(
            SubmissionRepository submissionRepository
    ) {

        this.submissionRepository = submissionRepository;
    }

    public SubmissionResponse submit(
            String shareToken,
            SubmissionRequest request
    ) throws SQLException {

        if (shareToken == null
                || !shareToken.matches("[a-fA-F0-9]{32}")) {

            throw new SurveyNotFoundException(
                    "Survey not found"
            );
        }

        if (request == null || request.answers() == null) {

            throw new ValidationException(
                    "Submission data is required"
            );
        }

        Response response =
                submissionRepository.savePublishedSubmission(
                        shareToken,
                        request
                );

        return new SubmissionResponse(
                response.getId(),
                "Survey successfully submitted"
        );
    }
}