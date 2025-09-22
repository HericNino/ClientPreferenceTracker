CREATE DATABASE IF NOT EXISTS preference_tracker;
USE preference_tracker;

-- Tablica za korisnike aplikacije
CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       role ENUM('ADMIN', 'ANALYST') NOT NULL,
                       active BOOLEAN DEFAULT TRUE,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tablica za klijente
CREATE TABLE clients (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         name VARCHAR(100) NOT NULL,
                         email VARCHAR(100) UNIQUE NOT NULL,
                         phone VARCHAR(20),
                         company VARCHAR(100),
                         address VARCHAR(255),
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tablica za proizvode
CREATE TABLE products (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          name VARCHAR(100) NOT NULL,
                          category VARCHAR(50),
                          description TEXT,
                          price DECIMAL(10, 2),
                          active BOOLEAN DEFAULT TRUE,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tablica za usluge
CREATE TABLE services (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          name VARCHAR(100) NOT NULL,
                          category VARCHAR(50),
                          description TEXT,
                          monthly_fee DECIMAL(10, 2),
                          active BOOLEAN DEFAULT TRUE,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tablica za preferencije
CREATE TABLE preferences (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             client_id BIGINT NOT NULL,
                             item_type ENUM('PRODUCT', 'SERVICE') NOT NULL,
                             item_id BIGINT NOT NULL,
                             rating INT CHECK (rating >= 1 AND rating <= 5),
                             notes TEXT,
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
                             UNIQUE KEY unique_preference (client_id, item_type, item_id)
);

-- Tablica za logove analiza
CREATE TABLE analysis_logs (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               analysis_type VARCHAR(50),
                               performed_by BIGINT,
                               results TEXT,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (performed_by) REFERENCES users(id)
);

-- Početni podaci
INSERT INTO users (username, password_hash, role) VALUES
                                                      ('admin', '$2a$10$YourHashedPasswordHere', 'ADMIN'),
                                                      ('analyst', '$2a$10$YourHashedPasswordHere', 'ANALYST');
INSERT INTO products (name, category, description, price) VALUES
                                                              ('Laptop Dell XPS', 'Elektronika', 'Profesionalni laptop', 1500.00),
                                                              ('Microsoft Office', 'Software', 'Office paket', 299.00),
                                                              ('Miš Logitech', 'Elektronika', 'Bežični miš', 45.00);

-- Dodaj test usluge
INSERT INTO services (name, category, description, monthly_fee) VALUES
                                                                    ('IT Podrška', 'Konzultacije', '24/7 podrška', 500.00),
                                                                    ('Cloud Hosting', 'Infrastruktura', 'AWS hosting', 250.00),
                                                                    ('Održavanje', 'Servis', 'Mjesečno održavanje', 150.00);