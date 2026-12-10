-- Khoi tao database webst3 va du lieu Roles mac dinh
IF DB_ID('webst3') IS NULL
BEGIN
    CREATE DATABASE webst3;
END
GO

USE webst3;
GO

INSERT INTO roles (name)
SELECT 'ROLE_USER'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_USER');

INSERT INTO roles (name)
SELECT 'ROLE_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_ADMIN');
GO
