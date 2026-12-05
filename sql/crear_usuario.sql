CREATE USER IF NOT EXISTS 'bicilog_app'@'localhost' IDENTIFIED BY 'Bicilog2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON bicilog.* TO 'bicilog_app'@'localhost';
FLUSH PRIVILEGES;

SELECT user, host FROM mysql.user;