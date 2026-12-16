INSERT INTO cinemas (name, city, address)
SELECT 'Koda XXI Grand Paragon', 'Semarang', 'Jl. Pemuda No. 118, Semarang Tengah'
WHERE NOT EXISTS (SELECT 1 FROM cinemas WHERE name = 'Koda XXI Grand Paragon' AND city = 'Semarang');

INSERT INTO cinemas (name, city, address)
SELECT 'Koda CGV DP Mall', 'Semarang', 'Jl. Pemuda No. 150, Sekayu, Semarang'
WHERE NOT EXISTS (SELECT 1 FROM cinemas WHERE name = 'Koda CGV DP Mall' AND city = 'Semarang');

INSERT INTO studios (cinema_id, name, studio_type, capacity)
SELECT c.id, 'Studio 1', 'REGULAR', 100
FROM cinemas c
WHERE c.name = 'Koda XXI Grand Paragon'
  AND NOT EXISTS (SELECT 1 FROM studios s WHERE s.cinema_id = c.id AND s.name = 'Studio 1');

INSERT INTO studios (cinema_id, name, studio_type, capacity)
SELECT c.id, 'Studio 2 IMAX', 'IMAX', 150
FROM cinemas c
WHERE c.name = 'Koda XXI Grand Paragon'
  AND NOT EXISTS (SELECT 1 FROM studios s WHERE s.cinema_id = c.id AND s.name = 'Studio 2 IMAX');

INSERT INTO studios (cinema_id, name, studio_type, capacity)
SELECT c.id, 'Auditorium 1', 'PREMIERE', 40
FROM cinemas c
WHERE c.name = 'Koda CGV DP Mall'
  AND NOT EXISTS (SELECT 1 FROM studios s WHERE s.cinema_id = c.id AND s.name = 'Auditorium 1');

INSERT INTO seats (studio_id, seat_number, seat_type, is_available)
SELECT s.id, v.seat_number, v.seat_type, TRUE
FROM studios s
JOIN cinemas c ON s.cinema_id = c.id
CROSS JOIN (
    VALUES
        ('A1', 'STANDARD'),
        ('A2', 'STANDARD'),
        ('B1', 'VIP'),
        ('B2', 'VIP')
) AS v(seat_number, seat_type)
WHERE c.name = 'Koda XXI Grand Paragon' AND s.name = 'Studio 1'
ON CONFLICT (studio_id, seat_number) DO NOTHING;

INSERT INTO seats (studio_id, seat_number, seat_type, is_available)
SELECT s.id, v.seat_number, v.seat_type, TRUE
FROM studios s
JOIN cinemas c ON s.cinema_id = c.id
CROSS JOIN (
    VALUES
        ('A1', 'STANDARD'),
        ('A2', 'STANDARD')
) AS v(seat_number, seat_type)
WHERE c.name = 'Koda XXI Grand Paragon' AND s.name = 'Studio 2 IMAX'
ON CONFLICT (studio_id, seat_number) DO NOTHING;
