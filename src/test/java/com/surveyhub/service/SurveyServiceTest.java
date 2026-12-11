package com.surveyhub.service;

import com.surveyhub.dto.CreateSurveyRequest;
import com.surveyhub.dto.UpdateSurveyRequest;
import com.surveyhub.dto.SurveyResponse;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Question;
import com.surveyhub.model.Survey;
import com.surveyhub.repository.QuestionRepository;
import com.surveyhub.repository.ResponseRepository;
import com.surveyhub.repository.SurveyRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SurveyServiceTest {

    private SurveyRepository surveyRepository;
    private ResponseRepository responseRepository;
    private QuestionRepository questionRepository;
    private SurveyService surveyService;

    private static final Long USER_ID = 1L;
    private static final Long SURVEY_ID = 10L;

    @BeforeEach
    void setUp() {

        surveyRepository = mock(SurveyRepository.class);
        responseRepository = mock(ResponseRepository.class);
        questionRepository = mock(QuestionRepository.class);

        surveyService = new SurveyService(
                surveyRepository,
                responseRepository,
                questionRepository
        );
    }

    private Survey createSurvey() {

        Survey survey = new Survey();

        survey.setId(SURVEY_ID);
        survey.setUserId(USER_ID);
        survey.setTitle("Test survey");
        survey.setDescription("Test description");
        survey.setShareToken("test-token");
        survey.setPublished(false);
        survey.setCreatedAt(LocalDateTime.now());

        return survey;
    }

    private void mockSurveySave() throws SQLException {

        when(surveyRepository.save(any(Survey.class)))
                .thenAnswer(invocation -> {

                    Survey survey = invocation.getArgument(0);

                    survey.setId(SURVEY_ID);
                    survey.setCreatedAt(LocalDateTime.now());

                    return survey;
                });
    }

    @Test
    void shouldCreateSurvey() throws SQLException {

        mockSurveySave();

        CreateSurveyRequest request =
                new CreateSurveyRequest(
                        "Student survey",
                        "Survey description"
                );

        SurveyResponse result =
                surveyService.createSurvey(USER_ID, request);

        assertEquals(SURVEY_ID, result.getId());
        assertEquals("Student survey", result.getTitle());
        assertEquals("Survey description",
                result.getDescription());

        assertFalse(result.isPublished());
        assertEquals(0, result.getResponseCount());
        assertNotNull(result.getCreatedAt());

        verify(surveyRepository).save(any(Survey.class));
    }

    @Test
    void shouldGenerateUniqueShareTokens() throws SQLException {

        mockSurveySave();

        CreateSurveyRequest request =
                new CreateSurveyRequest("Survey", null);

        SurveyResponse first =
                surveyService.createSurvey(USER_ID, request);

        SurveyResponse second =
                surveyService.createSurvey(USER_ID, request);

        assertNotNull(first.getShareToken());
        assertEquals(32, first.getShareToken().length());

        assertNotEquals(
                first.getShareToken(),
                second.getShareToken()
        );
    }

    @Test
    void shouldTrimSurveyFields() throws SQLException {

        mockSurveySave();

        CreateSurveyRequest request =
                new CreateSurveyRequest(
                        "  Test survey  ",
                        "  Description  "
                );

        SurveyResponse result =
                surveyService.createSurvey(USER_ID, request);

        assertEquals("Test survey", result.getTitle());
        assertEquals("Description", result.getDescription());
    }

    @Test
    void shouldCreateSurveyWithoutDescription()
            throws SQLException {

        mockSurveySave();

        SurveyResponse result =
                surveyService.createSurvey(
                        USER_ID,
                        new CreateSurveyRequest("Survey", null)
                );

        assertNull(result.getDescription());
    }

    @Test
    void shouldRejectEmptyTitle() {

        assertThrows(
                ValidationException.class,
                () -> surveyService.createSurvey(
                        USER_ID,
                        new CreateSurveyRequest(" ", null)
                )
        );

        verifyNoInteractions(surveyRepository);
    }

    @Test
    void shouldRejectTooLongTitle() {

        assertThrows(
                ValidationException.class,
                () -> surveyService.createSurvey(
                        USER_ID,
                        new CreateSurveyRequest(
                                "a".repeat(256), null)
                )
        );

        verifyNoInteractions(surveyRepository);
    }

    @Test
    void shouldRejectTooLongDescription() {

        assertThrows(
                ValidationException.class,
                () -> surveyService.createSurvey(
                        USER_ID,
                        new CreateSurveyRequest(
                                "Survey",
                                "a".repeat(2001))
                )
        );

        verifyNoInteractions(surveyRepository);
    }

    @Test
    void shouldRejectNullRequest() {

        assertThrows(
                ValidationException.class,
                () -> surveyService.createSurvey(
                        USER_ID, null)
        );

        verifyNoInteractions(surveyRepository);
    }

    @Test
    void shouldRejectInvalidUserId() {

        assertThrows(
                ValidationException.class,
                () -> surveyService.createSurvey(
                        -1L,
                        new CreateSurveyRequest("Survey", null)
                )
        );

        verifyNoInteractions(surveyRepository);
    }

    @Test
    void shouldReturnUserSurveys() throws SQLException {

        Survey survey = createSurvey();

        when(surveyRepository.findByUserId(USER_ID))
                .thenReturn(List.of(survey));

        when(responseRepository.countBySurveyId(SURVEY_ID))
                .thenReturn(5L);

        List<SurveyResponse> result =
                surveyService.getUserSurveys(USER_ID);

        assertEquals(1, result.size());
        assertEquals("Test survey", result.get(0).getTitle());
        assertEquals(5, result.get(0).getResponseCount());
    }

    @Test
    void shouldReturnEmptySurveyList() throws SQLException {

        when(surveyRepository.findByUserId(USER_ID))
                .thenReturn(List.of());

        assertTrue(
                surveyService.getUserSurveys(USER_ID).isEmpty()
        );

        verifyNoInteractions(responseRepository);
    }

    @Test
    void shouldReturnSurveyById() throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        when(responseRepository.countBySurveyId(SURVEY_ID))
                .thenReturn(3L);

        SurveyResponse result =
                surveyService.getSurvey(USER_ID, SURVEY_ID);

        assertEquals(SURVEY_ID, result.getId());
        assertEquals(3, result.getResponseCount());
    }

    @Test
    void shouldRejectUnknownSurvey() throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                SurveyNotFoundException.class,
                () -> surveyService.getSurvey(
                        USER_ID, SURVEY_ID)
        );
    }

    @Test
    void shouldRejectAccessToAnotherUsersSurvey()
            throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        assertThrows(
                SurveyNotFoundException.class,
                () -> surveyService.getSurvey(99L, SURVEY_ID)
        );

        verifyNoInteractions(responseRepository);
    }

    @Test
    void shouldUpdateSurvey() throws SQLException {

        Survey survey = createSurvey();

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(survey));

        when(surveyRepository.update(any(Survey.class)))
                .thenReturn(true);

        when(responseRepository.countBySurveyId(SURVEY_ID))
                .thenReturn(7L);

        UpdateSurveyRequest request =
                new UpdateSurveyRequest(
                        "Updated title",
                        "Updated description"
                );

        SurveyResponse result =
                surveyService.updateSurvey(
                        USER_ID, SURVEY_ID, request);

        assertEquals("Updated title", result.getTitle());
        assertEquals("Updated description",
                result.getDescription());

        assertEquals("test-token", result.getShareToken());
        assertEquals(7, result.getResponseCount());

        verify(surveyRepository).update(survey);
    }

    @Test
    void shouldRejectUpdateWithInvalidTitle()
            throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        assertThrows(
                ValidationException.class,
                () -> surveyService.updateSurvey(
                        USER_ID,
                        SURVEY_ID,
                        new UpdateSurveyRequest("", null)
                )
        );

        verify(surveyRepository, never())
                .update(any(Survey.class));
    }

    @Test
    void shouldRejectUpdateByAnotherUser()
            throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        assertThrows(
                SurveyNotFoundException.class,
                () -> surveyService.updateSurvey(
                        99L,
                        SURVEY_ID,
                        new UpdateSurveyRequest("Updated", null)
                )
        );

        verify(surveyRepository, never())
                .update(any(Survey.class));
    }

    @Test
    void shouldDeleteSurvey() throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        when(surveyRepository.delete(SURVEY_ID, USER_ID))
                .thenReturn(true);

        assertDoesNotThrow(
                () -> surveyService.deleteSurvey(
                        USER_ID, SURVEY_ID)
        );

        verify(surveyRepository).delete(SURVEY_ID, USER_ID);
    }

    @Test
    void shouldRejectDeletionByAnotherUser()
            throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        assertThrows(
                SurveyNotFoundException.class,
                () -> surveyService.deleteSurvey(
                        99L, SURVEY_ID)
        );

        verify(surveyRepository, never())
                .delete(anyLong(), anyLong());
    }

    @Test
    void shouldPublishSurvey() throws SQLException {

        Survey survey = createSurvey();

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(survey));

        when(questionRepository.findBySurveyId(SURVEY_ID))
                .thenReturn(List.of(new Question()));

        when(surveyRepository.updatePublishedStatus(
                SURVEY_ID, USER_ID, true))
                .thenReturn(true);

        SurveyResponse result =
                surveyService.publishSurvey(USER_ID, SURVEY_ID);

        assertTrue(result.isPublished());
        assertEquals("test-token", result.getShareToken());

        verify(surveyRepository)
                .updatePublishedStatus(
                        SURVEY_ID, USER_ID, true);
    }

    @Test
    void shouldRejectPublishingEmptySurvey()
            throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        when(questionRepository.findBySurveyId(SURVEY_ID))
                .thenReturn(List.of());

        assertThrows(
                ValidationException.class,
                () -> surveyService.publishSurvey(
                        USER_ID, SURVEY_ID)
        );

        verify(surveyRepository, never())
                .updatePublishedStatus(
                        anyLong(), anyLong(), anyBoolean());
    }

    @Test
    void shouldUnpublishSurvey() throws SQLException {

        Survey survey = createSurvey();
        survey.setPublished(true);

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(survey));

        when(surveyRepository.updatePublishedStatus(
                SURVEY_ID, USER_ID, false))
                .thenReturn(true);

        when(responseRepository.countBySurveyId(SURVEY_ID))
                .thenReturn(12L);

        SurveyResponse result =
                surveyService.unpublishSurvey(
                        USER_ID, SURVEY_ID);

        assertFalse(result.isPublished());
        assertEquals(12, result.getResponseCount());
        assertEquals("test-token", result.getShareToken());
    }

    @Test
    void shouldRejectPublishingByAnotherUser()
            throws SQLException {

        when(surveyRepository.findById(SURVEY_ID))
                .thenReturn(Optional.of(createSurvey()));

        assertThrows(
                SurveyNotFoundException.class,
                () -> surveyService.publishSurvey(
                        99L, SURVEY_ID)
        );

        verifyNoInteractions(questionRepository);

        verify(surveyRepository, never())
                .updatePublishedStatus(
                        anyLong(), anyLong(), anyBoolean());
    }

    @Test
    void shouldPropagateDatabaseError() throws SQLException {

        when(surveyRepository.save(any(Survey.class)))
                .thenThrow(new SQLException("Database error"));

        assertThrows(
                SQLException.class,
                () -> surveyService.createSurvey(
                        USER_ID,
                        new CreateSurveyRequest("Survey", null)
                )
        );
    }
}