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

-- DELETE FROM flyway_schema_history WHERE version = '4';