INSERT INTO categories (name)
VALUES
    ('Reguler'),
    ('VIP'),
    ('IMAX');

INSERT INTO tickets (event_name, price, available_stock, category_id, status, priority)
VALUES
    (
        'Avengers: Secret Wars - Reguler',
        50000.00,
        100,
        (SELECT id FROM categories WHERE name = 'Reguler'),
        'AVAILABLE',
        'MEDIUM'
    ),
    (
        'Avengers: Secret Wars - VIP',
        120000.00,
        30,
        (SELECT id FROM categories WHERE name = 'VIP'),
        'AVAILABLE',
        'MEDIUM'
    ),
    (
        'Dune: Messiah - IMAX 3D',
        85000.00,
        80,
        (SELECT id FROM categories WHERE name = 'IMAX'),
        'AVAILABLE',
        'MEDIUM'
    );