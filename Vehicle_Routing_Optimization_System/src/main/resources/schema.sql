CREATE TABLE IF NOT EXISTS persons (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    person_id BIGINT UNIQUE,
    CONSTRAINT fk_users_person FOREIGN KEY (person_id) REFERENCES persons(id),
    CONSTRAINT users_role_check
        CHECK (role IN ('ROLE_ADMIN', 'ROLE_USER', 'ROLE_CUSTOMER', 'ROLE_DRIVER'))
);

CREATE TABLE IF NOT EXISTS depots (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    x INTEGER NOT NULL,
    y INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS drivers (
    id BIGSERIAL PRIMARY KEY,
    person_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_drivers_person FOREIGN KEY (person_id) REFERENCES persons(id)
);

CREATE TABLE IF NOT EXISTS vehicles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    capacity DOUBLE PRECISION NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    depot_id BIGINT NOT NULL,
    driver_id BIGINT UNIQUE,
    CONSTRAINT fk_vehicle_depot FOREIGN KEY (depot_id) REFERENCES depots(id) ON DELETE CASCADE,
    CONSTRAINT fk_vehicle_driver FOREIGN KEY (driver_id) REFERENCES drivers(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS customers (
    id BIGSERIAL PRIMARY KEY,
    person_id BIGINT NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL,
    x INTEGER NOT NULL,
    y INTEGER NOT NULL,
    CONSTRAINT fk_customers_person FOREIGN KEY (person_id) REFERENCES persons(id)
);

CREATE TABLE IF NOT EXISTS deliveries (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    quantity DOUBLE PRECISION NOT NULL,
    notes TEXT,
    timestamp TIMESTAMP NOT NULL,
    CONSTRAINT fk_delivery_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS scenarios (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS scenario_vehicles (
    scenario_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    PRIMARY KEY (scenario_id, vehicle_id),
    CONSTRAINT fk_sc_veh_scenario FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_sc_veh_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS scenario_deliveries (
    scenario_id BIGINT NOT NULL,
    delivery_id BIGINT NOT NULL,
    PRIMARY KEY (scenario_id, delivery_id),
    CONSTRAINT fk_sc_del_scenario FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_sc_del_delivery FOREIGN KEY (delivery_id) REFERENCES deliveries(id) ON DELETE CASCADE
);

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
