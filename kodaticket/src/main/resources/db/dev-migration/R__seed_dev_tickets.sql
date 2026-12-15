INSERT INTO tickets (event_name, price, available_stock, category_id, status, priority)
SELECT 'Avengers: Secret Wars - Reguler', 50000.00, 100, c.id, 'AVAILABLE', 'MEDIUM'
FROM categories c
WHERE c.name = 'Reguler'
  AND NOT EXISTS (SELECT 1 FROM tickets WHERE event_name = 'Avengers: Secret Wars - Reguler');

INSERT INTO tickets (event_name, price, available_stock, category_id, status, priority)
SELECT 'Avengers: Secret Wars - VIP', 120000.00, 30, c.id, 'AVAILABLE', 'MEDIUM'
FROM categories c
WHERE c.name = 'VIP'
  AND NOT EXISTS (SELECT 1 FROM tickets WHERE event_name = 'Avengers: Secret Wars - VIP');

INSERT INTO tickets (event_name, price, available_stock, category_id, status, priority)
SELECT 'Dune: Messiah - IMAX 3D', 85000.00, 80, c.id, 'AVAILABLE', 'MEDIUM'
FROM categories c
WHERE c.name = 'IMAX'
  AND NOT EXISTS (SELECT 1 FROM tickets WHERE event_name = 'Dune: Messiah - IMAX 3D');
