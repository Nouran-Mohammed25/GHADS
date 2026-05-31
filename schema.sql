
CREATE DATABASE IF NOT EXISTS GHADS;
USE GHADS;


CREATE TABLE IF NOT EXISTS Organization (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    type VARCHAR(50),
    contact_info VARCHAR(150),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS `User` (
    id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role ENUM('ADMIN', 'COORDINATOR') NOT NULL,
    organization_id INT NULL,
    photo_path VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organization_id) REFERENCES Organization(id) ON DELETE SET NULL
);


CREATE TABLE IF NOT EXISTS Family (
    id INT PRIMARY KEY AUTO_INCREMENT,
    national_id VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    head_name VARCHAR(100),
    phone VARCHAR(20),
    address VARCHAR(200),
    vulnerability_level ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

=
CREATE TABLE IF NOT EXISTS AidDistribution (
    id INT PRIMARY KEY AUTO_INCREMENT,
    family_id INT NOT NULL,
    organization_id INT NOT NULL,
    user_id INT NOT NULL,
    aid_type VARCHAR(50) NOT NULL,
    distribution_date DATE NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (family_id) REFERENCES Family(id) ON DELETE CASCADE,
    FOREIGN KEY (organization_id) REFERENCES Organization(id),
    FOREIGN KEY (user_id) REFERENCES `User`(id)
);


INSERT IGNORE INTO Organization (name, type, contact_info) VALUES 
('الهلال الأحمر الفلسطيني', 'طبي', 'contact@redcrescent.ps'),
('الأونروا', 'إغاثي', 'info@unrwa.org');


INSERT IGNORE INTO `User` (full_name, username, password, email, role, organization_id) VALUES 
('system administration', 'admin', 'admin123', 'admin@ghads.com', 'ADMIN', NULL);

SHOW TABLES;
SELECT * FROM `User`;
SELECT * FROM Organization;
