INSERT INTO categories (name)
VALUES
    ('Reguler'),
    ('VIP'),
    ('IMAX'),
    ('Action'),
    ('Sci-Fi'),
    ('Drama')
ON CONFLICT (name) DO NOTHING;