INSERT INTO movies (title, duration_minutes, release_date, rating)
SELECT 'Interstellar', 169, DATE '2014-11-07', 'PG-13'
WHERE NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Interstellar');

INSERT INTO movies (title, duration_minutes, release_date, rating)
SELECT 'Inception', 148, DATE '2010-07-16', 'PG-13'
WHERE NOT EXISTS (SELECT 1 FROM movies WHERE title = 'Inception');

INSERT INTO movies_categories (movie_id, category_id)
SELECT m.id, c.id
FROM movies m
JOIN categories c ON c.name IN ('Sci-Fi', 'Drama')
WHERE m.title = 'Interstellar'
ON CONFLICT (movie_id, category_id) DO NOTHING;

INSERT INTO movies_categories (movie_id, category_id)
SELECT m.id, c.id
FROM movies m
JOIN categories c ON c.name IN ('Action', 'Sci-Fi')
WHERE m.title = 'Inception'
ON CONFLICT (movie_id, category_id) DO NOTHING;
