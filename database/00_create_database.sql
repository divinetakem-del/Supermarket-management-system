-- Creates the database and the MySQL account used by the application.
-- Run once as root. Replace CHANGE_ME by your own password first, and write the
-- same password in config/database.properties.

CREATE DATABASE IF NOT EXISTS supergest CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'supergest_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';

-- The application can read and write data, but it cannot change or drop tables.
GRANT SELECT, INSERT, UPDATE, DELETE ON supergest.* TO 'supergest_app'@'localhost';

USE supergest;
