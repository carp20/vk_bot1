-- Пользователи (профиль)
CREATE TABLE IF NOT EXISTS users (
    id      INTEGER PRIMARY KEY,
    vkID    INTEGER UNIQUE NOT NULL,
    name    TEXT
);

-- Состояния (сессия, живёт TTL)
CREATE TABLE IF NOT EXISTS user_states (
    vkID        INTEGER PRIMARY KEY,
    step_id     TEXT    NOT NULL,
    context     TEXT    NOT NULL DEFAULT '{}',
    updated_at  INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_user_states_updated ON user_states(updated_at);

-- Роли: (vkID, domain, role) — уникально
CREATE TABLE IF NOT EXISTS user_roles (
    id          INTEGER PRIMARY KEY,
    vkID        INTEGER NOT NULL,
    domain      TEXT    NOT NULL,
    role        TEXT    NOT NULL,
    granted_by  INTEGER,
    granted_at  INTEGER NOT NULL,
    UNIQUE(vkID, domain, role)
);
CREATE INDEX IF NOT EXISTS idx_user_roles_vk ON user_roles(vkID);

-- Регламенты ТО
CREATE TABLE IF NOT EXISTS regulations (
    id              INTEGER PRIMARY KEY,
    code            TEXT UNIQUE NOT NULL,     -- 'TO-1', 'TO-2', 'TO-3'
    title           TEXT NOT NULL,
    standard_hours  REAL NOT NULL             -- регламентное время, часы
);

-- Записи о выполненных ТО
CREATE TABLE IF NOT EXISTS maintenance_records (
    id              INTEGER PRIMARY KEY,
    vkID            INTEGER NOT NULL,
    regulation_id   INTEGER NOT NULL,
    departure_at    TEXT NOT NULL,      -- 'HH:mm'
    return_at       TEXT NOT NULL,      -- 'HH:mm'
    travel_out_hours REAL NOT NULL,
    travel_back_hours REAL NOT NULL,
    total_travel_hours REAL NOT NULL,
    work_hours      REAL NOT NULL,      -- возврат - выезд - дорога
    created_at      INTEGER NOT NULL,
    FOREIGN KEY(regulation_id) REFERENCES regulations(id)
);

-- Сид-данные регламентов (идемпотентно)
INSERT OR IGNORE INTO regulations(code, title, standard_hours) VALUES
    ('TO-1', 'ТО №1', 1.5),
    ('TO-2', 'ТО №2', 2.5),
    ('TO-3', 'ТО №3', 4.0);