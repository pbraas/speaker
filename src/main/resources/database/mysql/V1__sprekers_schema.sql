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
    country VARCHAR(500) NULL,
    email_address VARCHAR(190) NOT NULL,
    phone_number VARCHAR(50) NULL,
    birth_date DATE NULL,
    gender VARCHAR(30) NULL,
    social_links TEXT NULL,
    recent_travels TEXT NULL,
    presentation_topics TEXT NULL,
    cycling_route_year INT NULL,
    previous_presentation_count INT NULL,
    previous_presentation_occasion TEXT NULL,
    info_received BOOLEAN NOT NULL DEFAULT FALSE,
    photos_received BOOLEAN NOT NULL DEFAULT FALSE,
    speaker_note TEXT NULL,
    admin_note TEXT NULL,
    photo_data MEDIUMBLOB NULL,
    photo_content_type VARCHAR(32) NULL,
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

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT FALSE, 'Anna de Vries', 'Anna', 'de', 'Vries', 'Stationsstraat 12', '1234AB', 'Utrecht', 'Nederland', 'anna@example.com', '+31123456789', '1990-04-15', 'FEMALE', 'https://instagram.com/annafiets', 'Zuid-Europa en Baltische staten', 'Fietsen met kinderen', 2023, 2, 'Fietsevenement', TRUE, FALSE, 'Graag willen we meer familie- en schoolpresentaties.', 'Mock data voor admin test'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'anna@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT TRUE, 'Mark van Dijk', 'Mark', NULL, 'van Dijk', 'Korenweg 8', '5678CD', 'Rotterdam', 'Nederland', 'mark@example.com', '+31098765432', '1985-08-21', 'MALE', 'https://www.linkedin.com/in/markvandijk', 'Noord-Italië en Frankrijk', 'Treinreizen', 2021, 1, 'Radio-interview', FALSE, TRUE, 'Hele fijne gastspreker voor groepen over reizen en plannen.', 'Mock data voor admin test'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'mark@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT FALSE, 'Sofia Müller', 'Sofia', NULL, 'Müller', 'Berglaan 44', '4321EF', 'Amsterdam', 'Duitsland', 'sofia@example.com', '+491234567890', '1992-11-02', 'FEMALE', 'https://youtube.com/@sofiafiets', 'Zweden en Noorwegen', 'Lichte bepakking', 2024, 0, NULL, FALSE, FALSE, 'Zou graag een sessie geven voor jonge gezinnen.', 'Mock data voor admin test'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'sofia@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT TRUE, 'Alex Jansen', 'Alex', NULL, 'Jansen', 'Lindestraat 4', '1011AA', 'Amsterdam', 'Nederland', 'alex.jansen@example.com', '+31610000001', '1988-01-10', 'MALE', 'https://example.com/alex-jansen', 'Belgie en Noord-Frankrijk', 'Treinreizen en routeplanning', 2022, 3, 'Fiets en Wandelbeurs', TRUE, TRUE, 'Spreekt helder en met veel praktijkvoorbeelden.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'alex.jansen@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT FALSE, 'Anouk Peters', 'Anouk', NULL, 'Peters', 'Molenpad 17', '2012BB', 'Haarlem', 'Nederland', 'anouk.peters@example.com', '+31610000002', '1993-05-22', 'FEMALE', 'https://example.com/anouk-peters', 'Ierland en Schotland', 'Fietsen met kinderen', 2023, 1, 'Lokale fietsclub', TRUE, FALSE, 'Wil meer lezingen in het voorjaar.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'anouk.peters@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT TRUE, 'Bart Smit', 'Bart', NULL, 'Smit', 'Veldweg 89', '3013CC', 'Rotterdam', 'Nederland', 'bart.smit@example.com', '+31610000003', '1981-09-03', 'MALE', 'https://example.com/bart-smit', 'Duitsland en Tsjechie', 'Lichte bepakking', 2020, 4, 'Reisavond vereniging', FALSE, TRUE, 'Technische uitleg over materiaal is sterk.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'bart.smit@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT FALSE, 'Charlotte de Boer', 'Charlotte', 'de', 'Boer', 'Kerkstraat 33', '3512DD', 'Utrecht', 'Nederland', 'charlotte.deboer@example.com', '+31610000004', '1995-07-14', 'FEMALE', 'https://example.com/charlotte-deboer', 'Denemarken en Zuid-Zweden', 'Solo fietsreizen', 2024, 0, NULL, FALSE, FALSE, 'Nieuw talent, nog geen presentatie-ervaring.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'charlotte.deboer@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT TRUE, 'David van Loon', 'David', 'van', 'Loon', 'Rivierdijk 52', '5611EE', 'Eindhoven', 'Nederland', 'david.vanloon@example.com', '+31610000005', '1987-03-29', 'MALE', 'https://example.com/david-vanloon', 'Spanje en Portugal', 'Trein en fiets combineren', 2021, 2, 'Podcastinterview', TRUE, TRUE, 'Kan snel schakelen tussen publiekstypen.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'david.vanloon@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT FALSE, 'Eva Kuiper', 'Eva', NULL, 'Kuiper', 'Havenkade 6', '7411FF', 'Deventer', 'Nederland', 'eva.kuiper@example.com', '+31610000006', '1991-12-08', 'FEMALE', 'https://example.com/eva-kuiper', 'Oostenrijk en Slovenie', 'Klimmen in de Alpen', 2023, 1, 'Bibliotheek lezing', TRUE, FALSE, 'Vraag naar meer beeldmateriaal voor de website.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'eva.kuiper@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT TRUE, 'Farid El Amrani', 'Farid', NULL, 'El Amrani', 'Parklaan 28', '9712GG', 'Groningen', 'Nederland', 'farid.elamrani@example.com', '+31610000007', '1984-06-18', 'MALE', 'https://example.com/farid-elamrani', 'Marokko en Zuid-Spanje', 'Langeafstand en logistiek', 2019, 5, 'Reisfestival', TRUE, TRUE, 'Veel ervaring met meerdaagse events.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'farid.elamrani@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT FALSE, 'Gwen Visser', 'Gwen', NULL, 'Visser', 'Breestraat 71', '2311HH', 'Leiden', 'Nederland', 'gwen.visser@example.com', '+31610000008', '1996-10-26', 'FEMALE', 'https://example.com/gwen-visser', 'Polen en Baltische staten', 'Budget fietsreizen', 2024, 0, NULL, FALSE, FALSE, 'Heeft interesse in workshops voor beginners.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'gwen.visser@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT TRUE, 'Hugo van Dam', 'Hugo', 'van', 'Dam', 'Marktstraat 9', '6511JJ', 'Nijmegen', 'Nederland', 'hugo.vandam@example.com', '+31610000009', '1979-02-11', 'MALE', 'https://example.com/hugo-van-dam', 'Italie en Slovenie', 'Historische fietsroutes', 2020, 3, 'Museumavond', FALSE, TRUE, 'Publiek reageert goed op storytelling.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'hugo.vandam@example.com');

INSERT INTO speakers (approved, full_name, first_name, infix, last_name, address_line, postal_code, city, country, email_address, phone_number, birth_date, gender, social_links, recent_travels, presentation_topics, cycling_route_year, previous_presentation_count, previous_presentation_occasion, info_received, photos_received, speaker_note, admin_note)
SELECT FALSE, 'Iris Bakker', 'Iris', NULL, 'Bakker', 'Schoolweg 15', '8911KK', 'Leeuwarden', 'Nederland', 'iris.bakker@example.com', '+31610000010', '1994-04-01', 'FEMALE', 'https://example.com/iris-bakker', 'Noorwegen en Finland', 'Fietsen in koud weer', 2022, 1, 'Sportvereniging', TRUE, FALSE, 'Graag plannen in herfstperiode.', 'Aanvullende mock data'
WHERE NOT EXISTS (SELECT 1 FROM speakers WHERE email_address = 'iris.bakker@example.com');
