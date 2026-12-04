INSERT INTO persons (name, email, phone)
SELECT 'Alexandru Popescu', 'alex.popescu@gmail.com', '0721112233'
WHERE NOT EXISTS (SELECT 1 FROM customers)
  AND NOT EXISTS (SELECT 1 FROM persons WHERE email = 'alex.popescu@gmail.com');

INSERT INTO persons (name, email, phone)
SELECT 'Maria Ionescu', 'maria.ionescu@gmail.com', '0733445566'
WHERE NOT EXISTS (SELECT 1 FROM customers)
  AND NOT EXISTS (SELECT 1 FROM persons WHERE email = 'maria.ionescu@gmail.com');

INSERT INTO customers (person_id, address, x, y)
SELECT p.id, seed.address, seed.x, seed.y
FROM (VALUES
    ('alex.popescu@gmail.com', 'Str. Principală 15', 10, 20),
    ('maria.ionescu@gmail.com', 'Bd. Unirii 40', 15, 25)
) AS seed(email, address, x, y)
JOIN persons p ON p.email = seed.email
WHERE NOT EXISTS (SELECT 1 FROM customers);

INSERT INTO depots (name, x, y)
SELECT 'Depozitul Central București', 0, 0
WHERE EXISTS (SELECT 1 FROM customers c JOIN persons p ON p.id = c.person_id
              WHERE p.email IN ('alex.popescu@gmail.com', 'maria.ionescu@gmail.com'))
  AND NOT EXISTS (SELECT 1 FROM depots WHERE name = 'Depozitul Central București');

INSERT INTO vehicles (name, capacity, available, depot_id)
SELECT seed.name, seed.capacity, TRUE, d.id
FROM (VALUES
    ('Camionetă 1.5T', 1500.0),
    ('Dubă 3.5T', 3500.0)
) AS seed(name, capacity)
JOIN depots d ON d.name = 'Depozitul Central București'
WHERE EXISTS (SELECT 1 FROM customers c JOIN persons p ON p.id = c.person_id
              WHERE p.email IN ('alex.popescu@gmail.com', 'maria.ionescu@gmail.com'))
  AND NOT EXISTS (
      SELECT 1 FROM vehicles v
      WHERE v.name = seed.name AND v.depot_id = d.id
  );

INSERT INTO deliveries (customer_id, quantity, notes, timestamp)
SELECT c.id, seed.quantity, seed.notes, seed.delivery_time
FROM (VALUES
    ('alex.popescu@gmail.com', 250.0, 'Dev seed: livrare fragilă', TIMESTAMP '2030-01-01 10:00:00'),
    ('maria.ionescu@gmail.com', 500.0, 'Dev seed: livrare paletizată', TIMESTAMP '2030-01-01 12:00:00')
) AS seed(email, quantity, notes, delivery_time)
JOIN persons p ON p.email = seed.email
JOIN customers c ON c.person_id = p.id
WHERE NOT EXISTS (
    SELECT 1 FROM deliveries d
    WHERE d.customer_id = c.id AND d.notes = seed.notes
);

INSERT INTO scenarios (name)
SELECT 'Scenariul 1 - București Nord'
WHERE EXISTS (SELECT 1 FROM deliveries d JOIN customers c ON c.id = d.customer_id
              JOIN persons p ON p.id = c.person_id
              WHERE p.email IN ('alex.popescu@gmail.com', 'maria.ionescu@gmail.com'))
  AND NOT EXISTS (SELECT 1 FROM scenarios WHERE name = 'Scenariul 1 - București Nord');

INSERT INTO scenario_vehicles (scenario_id, vehicle_id)
SELECT s.id, v.id
FROM scenarios s
JOIN vehicles v ON v.name IN ('Camionetă 1.5T', 'Dubă 3.5T')
WHERE s.name = 'Scenariul 1 - București Nord'
  AND NOT EXISTS (
      SELECT 1 FROM scenario_vehicles sv
      WHERE sv.scenario_id = s.id AND sv.vehicle_id = v.id
  );

INSERT INTO scenario_deliveries (scenario_id, delivery_id)
SELECT s.id, d.id
FROM scenarios s
JOIN deliveries d ON d.notes IN ('Dev seed: livrare fragilă', 'Dev seed: livrare paletizată')
WHERE s.name = 'Scenariul 1 - București Nord'
  AND NOT EXISTS (
      SELECT 1 FROM scenario_deliveries sd
      WHERE sd.scenario_id = s.id AND sd.delivery_id = d.id
  );
