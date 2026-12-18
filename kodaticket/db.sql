-- 1. Putus paksa semua koneksi aktif ke koda_ticket
SELECT pg_terminate_backend(pid)
FROM pg_stat_activity
WHERE datname = 'koda_ticket'
  AND pid <> pg_backend_pid();

-- 2. Hapus dan buat ulang database
DROP DATABASE IF EXISTS koda_ticket;
CREATE DATABASE koda_ticket;

SELECT * FROM tickets;
SELECT * FROM categories;
SELECT * FROM movies;
SELECT * FROM cinemas;
SELECT * FROM studios;
SELECT * FROM seats;
SELECT * FROM showtimes;
SELECT * FROM showtime_seats;

SELECT * FROM app_users;
SELECT * FROM roles;
SELECT * FROM user_roles;

DELETE FROM app_users WHERE id = 4;

-- DELETE FROM flyway_schema_history WHERE version = '7';
DELETE FROM flyway_schema_history WHERE version = '7' AND success = false;

select * from flyway_schema_history;

INSERT INTO app_users (email,password_hash)
VALUES
('superadmin@admin.com','$2a$12$Ll2z1aupCn/yz/V5O7dQM.LmuMLEZa49wkhmbElcZBwE0uDUgufFS');
INSERT INTO user_roles (user_id, role_code) VALUES (14,'SUPER_ADMIN');
