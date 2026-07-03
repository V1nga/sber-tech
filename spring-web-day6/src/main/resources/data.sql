INSERT INTO users (name, email, password, role) VALUES
    ('Администратор', 'admin@example.com', '$2a$10$sObULulh5DhRbE/KqFg3WeVOmYRbmBgLn.DrKp/qIT64YJGT0TtaS', 'ADMIN'),
    ('Александр Шитов', 'alex@example.com', '$2a$10$iGf3qZqJwXwvR.khOFaDX.mbVpnk10rhYJtPgd6jMSkhJI0ukdfei', 'USER'),
    ('Мария Иванова', 'maria@example.com', '$2a$10$iGf3qZqJwXwvR.khOFaDX.mbVpnk10rhYJtPgd6jMSkhJI0ukdfei', 'USER');

-- user_id ссылается на порядок вставки выше: 1 - админ, 2 - Александр, 3 - Мария.
INSERT INTO books (title, author, user_id) VALUES
    ('Чистый код', 'Роберт Мартин', 2),
    ('Effective Java', 'Джошуа Блох', 2),
    ('Война и мир', 'Лев Толстой', 3),
    ('Грокаем алгоритмы', 'Адитья Бхаргава', 1);
