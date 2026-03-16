-- Создаем схему, если её нет
CREATE SCHEMA IF NOT EXISTS messenger;

-- Даем права
GRANT ALL PRIVILEGES ON SCHEMA messenger TO postgres;

-- Опционально: создаем расширения
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Устанавливаем search_path по умолчанию
ALTER DATABASE messenger_db SET search_path TO messenger, public;