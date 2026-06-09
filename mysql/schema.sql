CREATE DATABASE IF NOT EXISTS sportcomplex
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sportcomplex;

SET NAMES utf8mb4;

ALTER USER 'sport'@'%' IDENTIFIED WITH mysql_native_password BY 'sportpass';
FLUSH PRIVILEGES;

CREATE TABLE IF NOT EXISTS clients (
    client_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(160) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    registration_date DATE NOT NULL,
    status ENUM('active', 'inactive') NOT NULL DEFAULT 'active'
);

CREATE TABLE IF NOT EXISTS trainers (
    trainer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(160) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    max_sessions_day INT NOT NULL DEFAULT 5
);

CREATE TABLE IF NOT EXISTS sport_sections (
    section_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    sport_type VARCHAR(80) NOT NULL,
    level VARCHAR(50) NOT NULL,
    capacity INT NOT NULL
);

CREATE TABLE IF NOT EXISTS subscription_plans (
    plan_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    visits_count INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    duration_days INT NOT NULL
);

CREATE TABLE IF NOT EXISTS halls (
    hall_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    capacity INT NOT NULL
);

CREATE TABLE IF NOT EXISTS subscriptions (
    subscription_id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    section_id INT NOT NULL,
    plan_id INT NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE NOT NULL,
    visits_total INT NOT NULL,
    remaining_visits INT NOT NULL,
    status ENUM('active', 'expired') NOT NULL DEFAULT 'active',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_subscription_client FOREIGN KEY (client_id) REFERENCES clients(client_id),
    CONSTRAINT fk_subscription_section FOREIGN KEY (section_id) REFERENCES sport_sections(section_id),
    CONSTRAINT fk_subscription_plan FOREIGN KEY (plan_id) REFERENCES subscription_plans(plan_id)
);

CREATE TABLE IF NOT EXISTS training_sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    section_id INT NOT NULL,
    trainer_id INT NOT NULL,
    hall_id INT NOT NULL,
    start_at DATETIME NOT NULL,
    duration_minutes INT NOT NULL,
    max_places INT NOT NULL,
    CONSTRAINT fk_session_section FOREIGN KEY (section_id) REFERENCES sport_sections(section_id),
    CONSTRAINT fk_session_trainer FOREIGN KEY (trainer_id) REFERENCES trainers(trainer_id),
    CONSTRAINT fk_session_hall FOREIGN KEY (hall_id) REFERENCES halls(hall_id),
    INDEX idx_session_trainer_time (trainer_id, start_at),
    INDEX idx_session_hall_time (hall_id, start_at)
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    subscription_id INT NOT NULL,
    client_id INT NOT NULL,
    marked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attendance_session FOREIGN KEY (session_id) REFERENCES training_sessions(session_id),
    CONSTRAINT fk_attendance_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions(subscription_id),
    CONSTRAINT fk_attendance_client FOREIGN KEY (client_id) REFERENCES clients(client_id),
    CONSTRAINT uq_attendance_session_subscription UNIQUE (session_id, subscription_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    subscription_id INT NOT NULL,
    client_id INT NOT NULL,
    payment_type ENUM('sale', 'refund') NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    paid_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payment_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions(subscription_id),
    CONSTRAINT fk_payment_client FOREIGN KEY (client_id) REFERENCES clients(client_id)
);

INSERT INTO trainers (trainer_id, full_name, specialization, max_sessions_day) VALUES
    (1, 'Соколова Анна', 'Плавание', 5),
    (2, 'Ким Олег', 'Йога', 4),
    (3, 'Морозова Ирина', 'Фитнес', 5),
    (4, 'Орлов Денис', 'Бокс', 4)
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    specialization = VALUES(specialization),
    max_sessions_day = VALUES(max_sessions_day);

INSERT INTO halls (hall_id, title, capacity) VALUES
    (1, 'Бассейн', 20),
    (2, 'Зал 1', 18),
    (3, 'Зал 2', 16),
    (4, 'Зал 3', 14)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    capacity = VALUES(capacity);

INSERT INTO sport_sections (section_id, title, sport_type, level, capacity) VALUES
    (1, 'Плавание', 'Плавание', 'начальный', 20),
    (2, 'Йога', 'Йога', 'любой', 16),
    (3, 'Фитнес', 'Фитнес', 'средний', 18),
    (4, 'Бокс', 'Бокс', 'начальный', 14)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    sport_type = VALUES(sport_type),
    level = VALUES(level),
    capacity = VALUES(capacity);

INSERT INTO subscription_plans (plan_id, title, visits_count, price, duration_days) VALUES
    (1, 'Разовое занятие', 1, 600.00, 1),
    (2, 'Абонемент 8 занятий', 8, 3600.00, 30),
    (3, 'Абонемент 12 занятий', 12, 4800.00, 30)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    visits_count = VALUES(visits_count),
    price = VALUES(price),
    duration_days = VALUES(duration_days);

INSERT INTO clients (client_id, full_name, phone, registration_date, status) VALUES
    (1, 'Иванова Мария Сергеевна', '+7 902 111-22-33', '2026-06-01', 'active'),
    (2, 'Петров Алексей Николаевич', '+7 902 222-33-44', '2026-06-02', 'active'),
    (3, 'Смирнова Ольга Андреевна', '+7 902 333-44-55', '2026-06-03', 'active')
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    phone = VALUES(phone),
    registration_date = VALUES(registration_date),
    status = VALUES(status);

INSERT INTO subscriptions (subscription_id, client_id, section_id, plan_id, valid_from, valid_to, visits_total, remaining_visits, status) VALUES
    (1, 1, 1, 2, '2026-06-01', '2026-06-30', 8, 7, 'active'),
    (2, 2, 2, 2, '2026-06-02', '2026-07-01', 8, 8, 'active'),
    (3, 3, 4, 3, '2026-06-03', '2026-07-02', 12, 11, 'active')
ON DUPLICATE KEY UPDATE remaining_visits = VALUES(remaining_visits);

INSERT INTO training_sessions (session_id, section_id, trainer_id, hall_id, start_at, duration_minutes, max_places) VALUES
    (1, 1, 1, 1, '2026-06-01 18:00:00', 60, 20),
    (2, 1, 1, 1, '2026-06-03 18:00:00', 60, 20),
    (3, 2, 2, 3, '2026-06-04 19:00:00', 60, 16),
    (4, 3, 3, 2, '2026-06-06 12:00:00', 60, 18),
    (5, 4, 4, 4, '2026-06-08 20:00:00', 75, 14)
ON DUPLICATE KEY UPDATE max_places = VALUES(max_places);

INSERT INTO attendance (attendance_id, session_id, subscription_id, client_id, marked_at) VALUES
    (1, 1, 1, 1, '2026-06-01 18:05:00'),
    (2, 5, 3, 3, '2026-06-08 20:02:00')
ON DUPLICATE KEY UPDATE marked_at = VALUES(marked_at);

INSERT INTO payments (payment_id, subscription_id, client_id, payment_type, amount, paid_at) VALUES
    (1, 1, 1, 'sale', 3600.00, '2026-06-01 10:00:00'),
    (2, 2, 2, 'sale', 3600.00, '2026-06-02 10:00:00'),
    (3, 3, 3, 'sale', 4800.00, '2026-06-03 10:00:00')
ON DUPLICATE KEY UPDATE amount = VALUES(amount);
