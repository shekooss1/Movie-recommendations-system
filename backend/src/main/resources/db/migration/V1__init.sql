CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    gender_i      INT NOT NULL,
    age_i         INT NOT NULL,
    occ_i         INT NOT NULL
);

CREATE TABLE sessions (
    token   VARCHAR(36) PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id)
);

CREATE TABLE movies (
    id         BIGSERIAL PRIMARY KEY,
    model_idx  INT NOT NULL UNIQUE,
    title      VARCHAR(255) NOT NULL,
    year       INT,
    genres     VARCHAR(255),
    poster_url VARCHAR(500)
);

CREATE TABLE likes (
    user_id    BIGINT NOT NULL REFERENCES users(id),
    movie_id   BIGINT NOT NULL REFERENCES movies(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, movie_id)
);

CREATE TABLE reviews (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT NOT NULL REFERENCES users(id),
    movie_id   BIGINT NOT NULL REFERENCES movies(id),
    text       TEXT NOT NULL,
    fake_score DOUBLE PRECISION,
    status     VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
