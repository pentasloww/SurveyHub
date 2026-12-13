package com.surveyhub.service;

import com.surveyhub.dto.SubmissionRequest;
import com.surveyhub.dto.TestResult;
import com.surveyhub.dto.TestHistoryItem;
import com.surveyhub.exception.AuthenticationException;
import java.util.List;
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
    public TestResult submitTest(String shareToken, Long userId, SubmissionRequest request)
            throws SQLException {
        validateTestAccess(shareToken, userId);
        return submissionRepository.saveTestSubmission(shareToken, userId, request);
    }

    public TestResult getTestResult(String shareToken, Long userId) throws SQLException {
        validateTestAccess(shareToken, userId);
        return submissionRepository.getTestResult(shareToken, userId);
    }

    public List<TestHistoryItem> getTestHistory(Long userId) throws SQLException {
        if (userId == null || userId <= 0) throw new AuthenticationException("Authentication required");
        return submissionRepository.getTestHistory(userId);
    }

    private void validateTestAccess(String shareToken, Long userId) {
        if (userId == null || userId <= 0) throw new AuthenticationException("Authentication required");
        if (shareToken == null || !shareToken.matches("[a-fA-F0-9]{32}")) {
            throw new SurveyNotFoundException("Survey not found");
        }
    }
}
