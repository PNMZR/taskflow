CREATE TABLE app_users (
id BIGSERIAL PRIMARY KEY,
email VARCHAR(255) NOT NULL UNIQUE,
password VARCHAR(255) NOT NULL,
role VARCHAR(20) NOT NULL,
enabled BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE tasks (
id BIGSERIAL PRIMARY KEY,
title VARCHAR(500) NOT NULL,
description VARCHAR(2000),
done BOOLEAN NOT NULL DEFAULT FALSE,
priority VARCHAR(10),
owner_id BIGINT REFERENCES app_users(id),
created_at TIMESTAMPTZ,
updated_at TIMESTAMPTZ
);
INSERT INTO tasks (title, description, priority)
VALUES ('紧急: 修复线上故障', '', 'HIGH'),
('整理周会纪要', '简单记录', 'LOW');
