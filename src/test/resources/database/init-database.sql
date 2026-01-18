-- Создаем схему
CREATE SCHEMA IF NOT EXISTS tms;

-- Таблица пользователей
CREATE TABLE tms.users
(
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash BYTEA        NOT NULL, -- SHA-256 хэш пароля
    salt          BYTEA        NOT NULL, -- соль для хэша
    full_name     VARCHAR(100),
    role          VARCHAR(20) DEFAULT 'user',
    created_at    TIMESTAMP   DEFAULT NOW(),
    updated_at    TIMESTAMP   DEFAULT NOW()
);

-- Таблица проектов
CREATE TABLE tms.projects
(
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    status      VARCHAR(20) DEFAULT 'active',
    created_at  TIMESTAMP   DEFAULT NOW(),
    updated_at  TIMESTAMP   DEFAULT NOW()
);

-- Таблица задач
CREATE TABLE tms.tasks
(
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    status      VARCHAR(20) DEFAULT 'new',
    priority    VARCHAR(20) DEFAULT 'medium',
    assignee_id BIGINT       REFERENCES tms.users (id) ON DELETE SET NULL,
    project_id  BIGINT REFERENCES tms.projects (id) ON DELETE CASCADE,
    due_date    TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP   DEFAULT NOW(),
    updated_at  TIMESTAMP   DEFAULT NOW()
);

-- Таблица тегов
CREATE TABLE tms.tags
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Таблица связи задачи и тегов
CREATE TABLE tms.task_tags
(
    id      BIGSERIAL PRIMARY KEY,
    task_id BIGINT REFERENCES tms.tasks (id) ON DELETE CASCADE,
    tag_id  BIGINT REFERENCES tms.tags (id) ON DELETE CASCADE
);

-- Таблица комментариев
CREATE TABLE tms.comments
(
    id         BIGSERIAL PRIMARY KEY,
    task_id    BIGINT REFERENCES tms.tasks (id) ON DELETE CASCADE,
    author_id  BIGINT REFERENCES tms.users (id) ON DELETE SET NULL,
    content    TEXT   NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Сброс последовательностей, чтобы вставки с фиксированными id не ломались
ALTER SEQUENCE tms.users_id_seq RESTART WITH 4;
ALTER SEQUENCE tms.projects_id_seq RESTART WITH 3;
ALTER SEQUENCE tms.tasks_id_seq RESTART WITH 4;
ALTER SEQUENCE tms.tags_id_seq RESTART WITH 4;
ALTER SEQUENCE tms.task_tags_id_seq RESTART WITH 6;
ALTER SEQUENCE tms.comments_id_seq RESTART WITH 5;

-- Тестовые пользователи
INSERT INTO tms.users (id, username, email, password_hash, salt, full_name, role)
VALUES (1, 'alice', 'alice@example.com', decode('AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=', 'base64'),
        decode('AAAAAAAAAAAAAAAA', 'base64'), 'Alice Smith', 'user'),
       (2, 'bob', 'bob@example.com', decode('BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=', 'base64'),
        decode('BBBBBBBBBBBBBBBB', 'base64'), 'Bob Johnson', 'manager'),
       (3, 'carol', 'carol@example.com', decode('CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC=', 'base64'),
        decode('CCCCCCCCCCCCCCCC', 'base64'), 'Carol White', 'admin');

-- Тестовые проекты
INSERT INTO tms.projects (id, name, description, status)
VALUES (1, 'Project Alpha', 'First test project', 'active'),
       (2, 'Project Beta', 'Second test project', 'active');

-- Тестовые задачи (с фиксированными id)
INSERT INTO tms.tasks (id, title, description, status, priority, assignee_id, project_id, due_date)
VALUES (1, 'Task 1', 'First task description', 'new', 'high', 1, 1, '2026-01-20'),
       (2, 'Task 2', 'Second task description', 'in_progress', 'medium', 2, 1, '2026-01-25'),
       (3, 'Task 3', 'Third task description', 'done', 'low', 3, 2, '2026-01-30');

-- Тестовые теги (с фиксированными id)
INSERT INTO tms.tags (id, name)
VALUES (1, 'frontend'),
       (2, 'backend'),
       (3, 'urgent');

-- Связи задач и тегов (с фиксированными id)
INSERT INTO tms.task_tags (id, task_id, tag_id)
VALUES (1, 1, 1), -- Task 1 → frontend
       (2, 1, 3), -- Task 1 → urgent
       (3, 2, 2), -- Task 2 → backend
       (4, 3, 1), -- Task 3 → frontend
       (5, 3, 2); -- Task 3 → backend

-- Тестовые комментарии
INSERT INTO tms.comments (id, task_id, author_id, content)
VALUES (1, 1, 1, 'Alice: Started working on Task 1'),
       (2, 1, 2, 'Bob: Reviewed Task 1'),
       (3, 2, 2, 'Bob: Working on Task 2 now'),
       (4, 3, 3, 'Carol: Task 3 completed');
