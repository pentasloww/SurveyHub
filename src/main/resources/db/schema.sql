CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS surveys (
                                       id BIGSERIAL PRIMARY KEY,
                                       user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    share_token VARCHAR(100) NOT NULL UNIQUE,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS questions (
                                         id BIGSERIAL PRIMARY KEY,
                                         survey_id BIGINT NOT NULL REFERENCES surveys(id) ON DELETE CASCADE,
    question_text TEXT NOT NULL,
    question_type VARCHAR(30) NOT NULL,
    required BOOLEAN NOT NULL DEFAULT TRUE,
    position INTEGER NOT NULL,
    CHECK (question_type IN (
           'SINGLE_CHOICE',
           'MULTIPLE_CHOICE',
           'TEXT',
           'RATING'
                            )),
    CHECK (position >= 0),
    UNIQUE (survey_id, position)
    );

CREATE TABLE IF NOT EXISTS question_options (
                                                id BIGSERIAL PRIMARY KEY,
                                                question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    option_text TEXT NOT NULL,
    position INTEGER NOT NULL,
    CHECK (position >= 0),
    UNIQUE (question_id, position)
    );

CREATE TABLE IF NOT EXISTS responses (
                                         id BIGSERIAL PRIMARY KEY,
                                         survey_id BIGINT NOT NULL REFERENCES surveys(id) ON DELETE CASCADE,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS answers (
                                       id BIGSERIAL PRIMARY KEY,
                                       response_id BIGINT NOT NULL REFERENCES responses(id) ON DELETE CASCADE,
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    option_id BIGINT REFERENCES question_options(id) ON DELETE CASCADE,
    answer_text TEXT,
    CHECK (
(option_id IS NOT NULL AND answer_text IS NULL)
    OR
(option_id IS NULL AND answer_text IS NOT NULL)
    )
    );
CREATE TABLE IF NOT EXISTS question_images (
                                               question_id BIGINT PRIMARY KEY
                                               REFERENCES questions(id) ON DELETE CASCADE,

    file_name VARCHAR(255) NOT NULL,

    content_type VARCHAR(100) NOT NULL,

    image_data BYTEA NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CHECK (content_type IN (
           'image/jpeg',
           'image/png',
           'image/webp'
                           )),

    CHECK (octet_length(image_data) BETWEEN 1 AND 5242880)
    );

CREATE TABLE IF NOT EXISTS question_audio (
    question_id BIGINT PRIMARY KEY REFERENCES questions(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL CHECK (content_type IN ('audio/mpeg', 'audio/wav', 'audio/ogg')),
    audio_data BYTEA NOT NULL CHECK (octet_length(audio_data) BETWEEN 1 AND 10485760),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS question_video (
    question_id BIGINT PRIMARY KEY REFERENCES questions(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL CHECK (content_type IN ('video/mp4', 'video/webm')),
    video_data BYTEA NOT NULL CHECK (octet_length(video_data) BETWEEN 1 AND 26214400),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS question_youtube (
    question_id BIGINT PRIMARY KEY REFERENCES questions(id) ON DELETE CASCADE,
    video_id VARCHAR(11) NOT NULL CHECK (video_id ~ '^[A-Za-z0-9_-]{11}$')
);
CREATE TABLE IF NOT EXISTS question_pdf (
                                            question_id BIGINT PRIMARY KEY
                                            REFERENCES questions(id) ON DELETE CASCADE,

    file_name VARCHAR(255) NOT NULL,

    pdf_data BYTEA NOT NULL,

    created_at TIMESTAMP NOT NULL
    DEFAULT CURRENT_TIMESTAMP,

    CHECK (octet_length(pdf_data)
    BETWEEN 1 AND 10485760)
    );
-- Survey and test modes

ALTER TABLE surveys
    ADD COLUMN IF NOT EXISTS survey_mode VARCHAR(20)
    NOT NULL DEFAULT 'SURVEY'
    CHECK (survey_mode IN ('SURVEY', 'TEST'));


-- Question points and explanation

ALTER TABLE questions
    ADD COLUMN IF NOT EXISTS points INTEGER
    NOT NULL DEFAULT 1
    CHECK (points BETWEEN 1 AND 100);

ALTER TABLE questions
    ADD COLUMN IF NOT EXISTS explanation TEXT;


-- Correct answer options

ALTER TABLE question_options
    ADD COLUMN IF NOT EXISTS is_correct BOOLEAN
    NOT NULL DEFAULT FALSE;


-- Test participant

ALTER TABLE responses
    ADD COLUMN IF NOT EXISTS participant_user_id BIGINT
    REFERENCES users(id) ON DELETE CASCADE;


-- Test results

ALTER TABLE responses
    ADD COLUMN IF NOT EXISTS earned_points INTEGER
    CHECK (earned_points >= 0);

ALTER TABLE responses
    ADD COLUMN IF NOT EXISTS max_points INTEGER
    CHECK (
    (max_points IS NULL AND earned_points IS NULL)
    OR
    (max_points IS NOT NULL
    AND earned_points IS NOT NULL
    AND max_points > 0
    AND earned_points <= max_points)
    );


-- Prevent repeated test submissions

CREATE UNIQUE INDEX IF NOT EXISTS
    uq_responses_survey_participant
    ON responses (survey_id, participant_user_id)
    WHERE participant_user_id IS NOT NULL;
