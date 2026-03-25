-- Full reference schema for bookmybusticket (MySQL). Application also runs CREATE IF NOT EXISTS via DbInit.
DROP DATABASE IF EXISTS bookmybusticket;
CREATE DATABASE bookmybusticket;
USE bookmybusticket;

-- Disable FK checks during bulk DDL to allow flexible load order (re-enabled below).
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE admins (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(120) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  phone VARCHAR(20) NOT NULL
);

CREATE TABLE routes (
  id INT PRIMARY KEY AUTO_INCREMENT,
  source_city VARCHAR(80) NOT NULL,
  destination_city VARCHAR(80) NOT NULL,
  distance_km INT DEFAULT 0
);

CREATE TABLE buses (
  id INT PRIMARY KEY AUTO_INCREMENT,
  bus_name VARCHAR(100) NOT NULL,
  route_id INT,
  source_city VARCHAR(80) NOT NULL,
  destination_city VARCHAR(80) NOT NULL,
  departure_date DATE,
  departure_time VARCHAR(20) NOT NULL,
  arrival_date DATE,
  arrival_time VARCHAR(20),
  total_seats INT NOT NULL,
  fare DECIMAL(10,2) NOT NULL
);

CREATE TABLE bookings (
  id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT NOT NULL,
  bus_id INT NOT NULL,
  journey_date DATE NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  status VARCHAR(20) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE booking_seats (
  id INT PRIMARY KEY AUTO_INCREMENT,
  booking_id INT NOT NULL,
  bus_id INT NOT NULL,
  journey_date DATE NOT NULL,
  seat_no INT NOT NULL,
  UNIQUE KEY uk_seat (bus_id, journey_date, seat_no)
);

CREATE TABLE payments (
  id INT PRIMARY KEY AUTO_INCREMENT,
  booking_id INT UNIQUE NOT NULL,
  txn_id VARCHAR(80) NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  payment_status VARCHAR(20) NOT NULL,
  gateway VARCHAR(20) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

SET FOREIGN_KEY_CHECKS = 1;

-- Admin: username 'admin', password 'admin' (DbInit sets correct hash on app startup)
INSERT INTO admins (username, password_hash) VALUES ('admin', SHA2('admin', 256))
ON DUPLICATE KEY UPDATE username = VALUES(username), password_hash = VALUES(password_hash);

-- Routes (insert if not exists)
INSERT INTO routes (source_city, destination_city, distance_km) SELECT 'Delhi','Jaipur',280 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM routes WHERE source_city='Delhi' AND destination_city='Jaipur');
INSERT INTO routes (source_city, destination_city, distance_km) SELECT 'Delhi','Lucknow',550 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM routes WHERE source_city='Delhi' AND destination_city='Lucknow');
INSERT INTO routes (source_city, destination_city, distance_km) SELECT 'Bengaluru','Hyderabad',570 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM routes WHERE source_city='Bengaluru' AND destination_city='Hyderabad');
INSERT INTO routes (source_city, destination_city, distance_km) SELECT 'Mumbai','Pune',150 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM routes WHERE source_city='Mumbai' AND destination_city='Pune');
INSERT INTO routes (source_city, destination_city, distance_km) SELECT 'Chennai','Bengaluru',350 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM routes WHERE source_city='Chennai' AND destination_city='Bengaluru');
INSERT INTO routes (source_city, destination_city, distance_km) SELECT 'Kolkata','Patna',535 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM routes WHERE source_city='Kolkata' AND destination_city='Patna');

-- Seed buses: Run app to get ~100 buses via DbInit. Sample buses below for schema-only runs:
INSERT INTO buses (bus_name, route_id, source_city, destination_city, departure_date, departure_time, arrival_date, arrival_time, total_seats, fare)
SELECT 'BookMyBusTicket Express 101', r.id, r.source_city, r.destination_city, CURDATE(), '07:00', CURDATE(), '12:30', 40, 699.00 FROM routes r WHERE r.source_city='Delhi' AND r.destination_city='Jaipur' LIMIT 1;
INSERT INTO buses (bus_name, route_id, source_city, destination_city, departure_date, departure_time, arrival_date, arrival_time, total_seats, fare)
SELECT 'CityLink 303', r.id, r.source_city, r.destination_city, CURDATE(), '06:00', CURDATE(), '10:00', 36, 499.00 FROM routes r WHERE r.source_city='Mumbai' AND r.destination_city='Pune' LIMIT 1;

-- Core tables: users/admins, routes/buses, bookings with per-seat rows and payment audit.
-- booking_seats.uk_seat enforces one assignment per bus+journey_date+seat; app seeds more data on startup.
-- DbInit overwrites admin password hash to match application HashUtil for consistent login.
