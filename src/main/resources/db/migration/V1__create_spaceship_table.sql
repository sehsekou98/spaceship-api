CREATE TABLE spaceship (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           name VARCHAR(100) NOT NULL,
                           series_or_movie VARCHAR(100) NOT NULL,
                           description VARCHAR(500)
);

CREATE INDEX idx_spaceship_name ON spaceship (name);