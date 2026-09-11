CREATE TABLE IF NOT EXISTS speakers (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    full_name VARCHAR(200) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    infix VARCHAR(50) NULL,
    last_name VARCHAR(100) NOT NULL,
    address_line VARCHAR(255) NULL,
    postal_code VARCHAR(20) NULL,
    city VARCHAR(120) NULL,
    email_address VARCHAR(190) NOT NULL,
    phone_number VARCHAR(50) NULL,
    birth_date DATE NULL,
    gender VARCHAR(30) NULL,
    social_links TEXT NULL,
    recent_travels TEXT NULL,
    speaker_note TEXT NULL,
    admin_note TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_speakers_email UNIQUE (email_address)
);

CREATE TABLE IF NOT EXISTS topics (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    topic_type VARCHAR(30) NOT NULL,
    custom_option BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_topics_name_type UNIQUE (name, topic_type)
);

CREATE TABLE IF NOT EXISTS speaker_topics (
    speaker_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    custom_description VARCHAR(255) NULL,
    PRIMARY KEY (speaker_id, topic_id),
    CONSTRAINT fk_speaker_topics_speaker FOREIGN KEY (speaker_id) REFERENCES speakers (id) ON DELETE CASCADE,
    CONSTRAINT fk_speaker_topics_topic FOREIGN KEY (topic_id) REFERENCES topics (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS presentations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    speaker_id BIGINT NOT NULL,
    presentation_date DATE NOT NULL,
    subject VARCHAR(200) NOT NULL,
    occasion VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_presentations_speaker FOREIGN KEY (speaker_id) REFERENCES speakers (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_accounts (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    speaker_id BIGINT NULL,
    email_address VARCHAR(190) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role_name VARCHAR(30) NOT NULL,
    activation_token VARCHAR(120) NULL,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_accounts_email UNIQUE (email_address),
    CONSTRAINT uq_user_accounts_speaker UNIQUE (speaker_id),
    CONSTRAINT fk_user_accounts_speaker FOREIGN KEY (speaker_id) REFERENCES speakers (id) ON DELETE CASCADE
);

INSERT INTO topics (name, topic_type, custom_option)
SELECT 'Nederland', 'COUNTRY', FALSE
WHERE NOT EXISTS (
    SELECT 1 FROM topics WHERE name = 'Nederland' AND topic_type = 'COUNTRY'
);

INSERT INTO topics (name, topic_type, custom_option)
SELECT 'Frankrijk', 'COUNTRY', FALSE
WHERE NOT EXISTS (
    SELECT 1 FROM topics WHERE name = 'Frankrijk' AND topic_type = 'COUNTRY'
);

INSERT INTO topics (name, topic_type, custom_option)
SELECT 'Duitsland', 'COUNTRY', FALSE
WHERE NOT EXISTS (
    SELECT 1 FROM topics WHERE name = 'Duitsland' AND topic_type = 'COUNTRY'
);

INSERT INTO topics (name, topic_type, custom_option)
SELECT 'Treinreizen', 'SUBJECT', FALSE
WHERE NOT EXISTS (
    SELECT 1 FROM topics WHERE name = 'Treinreizen' AND topic_type = 'SUBJECT'
);

INSERT INTO topics (name, topic_type, custom_option)
SELECT 'Lichte bepakking', 'SUBJECT', FALSE
WHERE NOT EXISTS (
    SELECT 1 FROM topics WHERE name = 'Lichte bepakking' AND topic_type = 'SUBJECT'
);

INSERT INTO topics (name, topic_type, custom_option)
SELECT 'Fietsen met kinderen', 'SUBJECT', FALSE
WHERE NOT EXISTS (
    SELECT 1 FROM topics WHERE name = 'Fietsen met kinderen' AND topic_type = 'SUBJECT'
);

INSERT INTO topics (name, topic_type, custom_option)
SELECT 'Overig', 'SUBJECT', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM topics WHERE name = 'Overig' AND topic_type = 'SUBJECT'
);
