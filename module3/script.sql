DROP TABLE IF EXISTS certificates CASCADE;
DROP TABLE IF EXISTS participations CASCADE;
DROP TABLE IF EXISTS events CASCADE;
DROP TABLE IF EXISTS event_types CASCADE;
DROP TABLE IF EXISTS volunteers CASCADE;

CREATE TABLE volunteers (
    id SERIAL PRIMARY KEY,
    fio VARCHAR(200) NOT NULL,
    birth_date DATE NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    registered_at DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE event_types (
    id SERIAL PRIMARY KEY,
    type_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE events (
    id SERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    datetime TIMESTAMP NOT NULL,
    location VARCHAR(300) NOT NULL,
    type_id INTEGER NOT NULL REFERENCES event_types(id),
    organizer VARCHAR(200) NOT NULL
);

CREATE TABLE participations (
    id SERIAL PRIMARY KEY,
    volunteer_id INTEGER NOT NULL REFERENCES volunteers(id) ON DELETE CASCADE,
    event_id INTEGER NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    hours_worked NUMERIC(4,1) NOT NULL CHECK (hours_worked >= 0),
    confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    confirmed_by VARCHAR(200),
    confirmed_at TIMESTAMP,
    UNIQUE(volunteer_id, event_id)
);

CREATE TABLE certificates (
    id SERIAL PRIMARY KEY,
    volunteer_id INTEGER NOT NULL REFERENCES volunteers(id) ON DELETE CASCADE,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL,
    total_hours NUMERIC(6,1) NOT NULL CHECK (total_hours > 0),
    issued_at DATE NOT NULL DEFAULT CURRENT_DATE,
    cert_number VARCHAR(50) NOT NULL UNIQUE,
    hash text NOT NULL,
    CHECK (to_date >= from_date)
);

INSERT INTO event_types (type_name) VALUES
    ('Экология'), ('Соцподдержка'), ('Образование'),
    ('Здравоохранение'), ('Культура'), ('Спорт'), ('Фестивали');

INSERT INTO volunteers (fio, birth_date, phone, email, registered_at) VALUES
    ('Иванов Иван Иванович', '1995-03-15', '+7-900-111-1111', 'ivanov@mail.ru', '2025-01-10'),
    ('Петрова Анна Сергеевна', '1998-07-22', '+7-900-222-2222', 'petrova@mail.ru', '2025-02-15'),
    ('Сидоров Пётр Александрович', '2000-11-08', '+7-900-333-3333', 'sidorov@mail.ru', '2025-03-01'),
    ('Васильева Ольга Дмитриевна', '1997-05-12', '+7-900-444-4444', 'vasileva@mail.ru', '2025-01-20'),
    ('Кузнецов Алексей Петрович', '1999-09-03', '+7-900-555-5555', 'kuznetsov@mail.ru', '2025-02-10');

INSERT INTO events (title, datetime, location, type_id, organizer) VALUES
    ('Уборка парка', '2025-10-20 09:00:00', 'Парк Горького', 1, 'Экодвижение'),
    ('Помощь в приюте', '2025-10-25 10:00:00', 'Приют Дружок', 2, 'Фонд помощи'),
    ('Фестиваль добра', '2025-11-01 11:00:00', 'Центральная площадь', 7, 'Администрация'),
    ('Помощь пожилым', '2025-11-05 14:00:00', 'Дом ветеранов', 2, 'Соцслужба'),
    ('Посадка деревьев', '2025-11-12 08:00:00', 'Лесопарк', 1, 'Экодвижение'),
    ('Урок программирования', '2025-11-18 10:00:00', 'Школа №5', 3, 'IT-Волонтеры'),
    ('Благоустройство двора', '2025-11-22 09:00:00', 'Двор на ул. Ленина', 1, 'ЖКХ'),
    ('Спортивный праздник', '2025-11-28 11:00:00', 'Стадион', 6, 'Спортклуб'),
    ('День города', '2025-12-01 12:00:00', 'Площадь', 7, 'Мэрия'),
    ('Культурный марафон', '2025-12-05 15:00:00', 'Музей', 5, 'Минкультуры'),
    ('Лекция в библиотеке', '2025-12-08 14:00:00', 'Библиотека', 3, 'Минобразования'),
    ('Сбор макулатуры', '2025-12-09 10:00:00', 'Школа №3', 1, 'Экодвижение');

INSERT INTO participations (volunteer_id, event_id, hours_worked, confirmed, confirmed_by, confirmed_at) VALUES
    (1, 1, 4.0, TRUE, 'Куратор Смирнов', '2025-10-21 10:00:00'),
    (1, 2, 3.5, TRUE, 'Куратор Белова', '2025-10-26 15:00:00'),
    (1, 4, 5.0, TRUE, 'Куратор Белова', '2025-11-06 12:00:00'),
    (1, 5, 3.0, TRUE, 'Куратор Иванов', '2025-11-13 11:00:00'),
    (1, 6, 6.0, TRUE, 'Куратор Иванов', '2025-11-19 14:00:00'),
    (1, 8, 4.5, TRUE, 'Куратор Петров', '2025-11-29 10:00:00'),
    (1, 10, 5.5, TRUE, 'Куратор Белова', '2025-12-06 09:00:00'),
    (2, 1, 4.0, TRUE, 'Куратор Смирнов', '2025-10-21 10:00:00'),
    (2, 3, 5.5, TRUE, 'Куратор Петров', '2025-11-02 16:00:00'),
    (2, 5, 2.5, TRUE, 'Куратор Иванов', '2025-11-13 11:00:00'),
    (2, 7, 4.5, TRUE, 'Куратор Смирнов', '2025-11-23 11:00:00'),
    (2, 9, 3.0, TRUE, 'Куратор Васильев', '2025-12-02 13:00:00'),
    (2, 11, 4.0, FALSE, NULL, NULL),
    (3, 2, 4.5, TRUE, 'Куратор Белова', '2025-10-26 15:00:00'),
    (3, 4, 3.5, TRUE, 'Куратор Белова', '2025-11-06 12:00:00'),
    (3, 6, 5.0, TRUE, 'Куратор Иванов', '2025-11-19 14:00:00'),
    (3, 8, 3.5, TRUE, 'Куратор Петров', '2025-11-29 10:00:00'),
    (3, 10, 5.5, TRUE, 'Куратор Сидорова', '2025-12-06 10:00:00'),
    (3, 12, 4.0, TRUE, 'Куратор Белова', '2025-12-09 11:00:00'),
    (4, 3, 6.0, TRUE, 'Куратор Петров', '2025-11-02 16:00:00'),
    (4, 5, 3.5, TRUE, 'Куратор Иванов', '2025-11-13 11:00:00'),
    (4, 6, 4.0, TRUE, 'Куратор Иванов', '2025-11-19 14:00:00'),
    (4, 8, 5.0, TRUE, 'Куратор Васильев', '2025-11-29 09:00:00'),
    (4, 9, 4.5, TRUE, 'Куратор Васильев', '2025-12-02 13:00:00'),
    (4, 11, 3.0, TRUE, 'Куратор Петров', '2025-12-08 10:00:00'),
    (5, 1, 3.0, TRUE, 'Куратор Смирнов', '2025-10-21 10:00:00'),
    (5, 3, 4.0, TRUE, 'Куратор Петров', '2025-11-02 16:00:00'),
    (5, 7, 4.5, TRUE, 'Куратор Смирнов', '2025-11-23 11:00:00'),
    (5, 9, 5.0, TRUE, 'Куратор Васильев', '2025-12-02 13:00:00'),
    (5, 10, 6.5, TRUE, 'Куратор Белова', '2025-12-06 09:00:00'),
    (5, 12, 3.5, FALSE, NULL, NULL);

INSERT INTO certificates (volunteer_id, from_date, to_date, total_hours, issued_at, cert_number, hash) VALUES
    (1, '2025-10-01', '2025-12-08', 31.5, '2025-12-08', 'CERT-2025-000001', '7f8e3b2a1c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1'),
    (2, '2025-10-01', '2025-12-08', 19.5, '2025-12-08', 'CERT-2025-000002', '1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a2b'),
    (3, '2025-10-01', '2025-12-09', 26.0, '2025-12-09', 'CERT-2025-000003', 'a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0c1d2e3f4a5b6c7d8e9f0a1b2'),
    (4, '2025-11-01', '2025-12-08', 26.0, '2025-12-08', 'CERT-2025-000004', 'f1e2d3c4b5a6f7e8d9c0b1a2f3e4d5c6b7a8f9e0d1c2b3a4f5e6d7c8b9a0f1e2'),
    (5, '2025-10-01', '2025-12-06', 23.0, '2025-12-07', 'CERT-2025-000005', '9f8e7d6c5b4a3f2e1d0c9b8a7f6e5d4c3b2a1f0e9d8c7b6a5f4e3d2c1b0a9f8');

