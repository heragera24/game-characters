-- Начальные данные для демонстрации

INSERT INTO game_class (name, description) VALUES
('Warrior', 'Сильный воин ближнего боя'),
('Mage',    'Маг, владеющий заклинаниями'),
('Archer',  'Меткий стрелок из лука'),
('Healer',  'Лекарь, поддерживающий команду');

INSERT INTO skill (name, description) VALUES
('Fireball',    'Огненный шар'),
('Shield Block','Блок щитом'),
('Heal',        'Лечение союзника'),
('Double Shot', 'Двойной выстрел'),
('Stealth',     'Невидимость');

INSERT INTO game_character (name, char_level, health, strength, game_class_id) VALUES
('Aragorn',   25, 320, 85, 1),
('Merlin',    40, 180, 40, 2),
('Legolas',   30, 210, 70, 3),
('Elara',     18, 160, 30, 4),
('Brienne',   12, 260, 75, 1),
('Morgana',   35, 170, 45, 2);

INSERT INTO character_skill (character_id, skill_id) VALUES
(1, 2), (1, 5),
(2, 1), (2, 3),
(3, 4), (3, 5),
(4, 3),
(5, 2),
(6, 1), (6, 5);
