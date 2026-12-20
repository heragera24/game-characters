-- Таблица классов героев (Воин, Маг...). Связь 1:N: один класс -> много персонажей
CREATE TABLE game_class (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Таблица умений
CREATE TABLE skill (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Таблица персонажей. game_class_id — внешний ключ на game_class
CREATE TABLE game_character (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50) NOT NULL UNIQUE,
    char_level    INT         NOT NULL,
    health        INT         NOT NULL,
    strength      INT         NOT NULL,
    game_class_id BIGINT      NOT NULL,
    FOREIGN KEY (game_class_id) REFERENCES game_class(id)
);

-- Связующая таблица для связи N:M (персонаж <-> умение)
CREATE TABLE character_skill (
    character_id BIGINT NOT NULL,
    skill_id     BIGINT NOT NULL,
    PRIMARY KEY (character_id, skill_id),
    FOREIGN KEY (character_id) REFERENCES game_character(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id)     REFERENCES skill(id)          ON DELETE CASCADE
);
