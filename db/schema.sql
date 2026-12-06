-- Tables used by the application (PostgreSQL).
CREATE TABLE IF NOT EXISTS users_socialmedia (
    id       SERIAL       PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    email    VARCHAR(255) NOT NULL UNIQUE,
    age      INT          NOT NULL CHECK (age BETWEEN 0 AND 150)
);
