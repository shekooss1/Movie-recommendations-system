ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER';

CREATE TABLE ratings (
    user_id    BIGINT NOT NULL REFERENCES users(id),
    movie_id   BIGINT NOT NULL REFERENCES movies(id),
    stars      INT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, movie_id)
);
