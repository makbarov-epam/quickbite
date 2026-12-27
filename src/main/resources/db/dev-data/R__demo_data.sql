-- src/main/resources/db/dev-data/R__demo_data.sql (re-runs whenever its checksum changes)
INSERT INTO restaurant (id, name, address, time_zone, opens_at, closes_at) VALUES
    (1, 'Plov House',    '12 Market St', 'Europe/Berlin', '00:00', '00:00'),
    (2, 'Night Noodles', '3 Station Rd', 'Europe/Berlin', '18:00', '02:00')
ON CONFLICT (id) DO NOTHING;

INSERT INTO menu_item (id, restaurant_id, name, price_amount, price_currency, available, portions_left) VALUES
    (101, 1, 'Plov',      8.50,  'EUR', true,  20),
    (102, 1, 'Green tea', 2.20,  'EUR', true,  -1),
    (103, 1, 'Samsa',     1.90,  'EUR', false, -1),
    (201, 2, 'Ramen',     11.90, 'EUR', true,  -1)
ON CONFLICT (id) DO NOTHING;

-- explicit ids don't advance identity sequences: move them past the demo rows
SELECT setval(pg_get_serial_sequence('restaurant', 'id'), GREATEST((SELECT max(id) FROM restaurant), 999));
SELECT setval(pg_get_serial_sequence('menu_item', 'id'),  GREATEST((SELECT max(id) FROM menu_item), 999));
