CREATE TABLE articles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    text TEXT NOT NULL,
    author VARCHAR(255) NOT NULL,
    publication_date DATE NOT NULL
);

CREATE TABLE videos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    url VARCHAR(2048) NOT NULL,
    duration INTEGER NOT NULL CHECK (duration > 0)
);

CREATE TABLE podcasts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(255) NOT NULL
);

CREATE TABLE podcast_episodes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    podcast_id BIGINT NOT NULL REFERENCES podcasts (id) ON DELETE CASCADE,
    number INTEGER NOT NULL CHECK (number > 0),
    title VARCHAR(255) NOT NULL,
    audio_url VARCHAR(2048) NOT NULL,
    duration INTEGER NOT NULL CHECK (duration > 0)
);

CREATE INDEX podcast_episodes_podcast_id_idx ON podcast_episodes (podcast_id);
