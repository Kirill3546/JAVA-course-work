CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL
    );

CREATE TABLE IF NOT EXISTS categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS artifacts (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    photo_url VARCHAR(255),
    creation_year INTEGER,
    location VARCHAR(255),
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id BIGINT REFERENCES categories(id) ON DELETE SET NULL
    );

-- Індекси для прискорення фільтрації (про які я казав раніше)
CREATE INDEX IF NOT EXISTS idx_artifact_year ON artifacts(creation_year);
CREATE INDEX IF NOT EXISTS idx_artifact_category ON artifacts(category_id);

-- Стартові дані
INSERT INTO categories (name) VALUES ('Одяг'), ('Побут'), ('Фотографії'), ('Документи')
    ON CONFLICT DO NOTHING;