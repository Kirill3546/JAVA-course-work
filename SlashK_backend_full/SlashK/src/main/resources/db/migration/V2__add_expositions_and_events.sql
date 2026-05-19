-- V2: Додаємо Експозиції та Івенти/Виставки

CREATE TABLE IF NOT EXISTS expositions (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    start_date  DATE,
    end_date    DATE,
    -- категорія необов'язкова (NULL = без категорії)
    category_id BIGINT REFERENCES categories(id) ON DELETE SET NULL
);

-- Зв'язок Many-to-Many між експозицією і артефактами
CREATE TABLE IF NOT EXISTS exposition_artifacts (
    exposition_id BIGINT NOT NULL REFERENCES expositions(id) ON DELETE CASCADE,
    artifact_id   BIGINT NOT NULL REFERENCES artifacts(id)  ON DELETE CASCADE,
    PRIMARY KEY (exposition_id, artifact_id)
);

-- EventType: EXHIBITION — виставка, EVENT — разовий захід
CREATE TABLE IF NOT EXISTS events (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    event_date    TIMESTAMP   NOT NULL,
    -- Бізнес-тип: чітко розмежовуємо виставки від інших івентів
    type          VARCHAR(20) NOT NULL CHECK (type IN ('EXHIBITION', 'EVENT')),
    exposition_id BIGINT NOT NULL REFERENCES expositions(id) ON DELETE CASCADE
);

-- Індекси для типових запитів
CREATE INDEX IF NOT EXISTS idx_exposition_category ON expositions(category_id);
CREATE INDEX IF NOT EXISTS idx_event_exposition    ON events(exposition_id);
CREATE INDEX IF NOT EXISTS idx_event_type          ON events(type);

-- Стартові дані: приклад двох виставок і одного івенту
INSERT INTO expositions (name, description, start_date, end_date)
VALUES
    ('Загублена пам''ять', 'Артефакти повсякденного побуту ХХ ст.', '2025-01-01', '2025-06-30'),
    ('Між двох воєн', 'Документи та фотографії 1918–1939 рр.', '2025-03-01', NULL)
ON CONFLICT DO NOTHING;
