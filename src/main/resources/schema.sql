SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS panel_promos;
DROP TABLE IF EXISTS panel_info;
DROP TABLE IF EXISTS panel_link;
DROP TABLE IF EXISTS panel_content;
DROP TABLE IF EXISTS map_blocks;
DROP TABLE IF EXISTS navigations;
DROP TABLE IF EXISTS organisations;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS organisers;
DROP TABLE IF EXISTS customer_login;

SET FOREIGN_KEY_CHECKS = 1;

-- User Table
CREATE TABLE IF NOT EXISTS users(
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) COMMENT 'Organiser Username',
    access_code VARCHAR(20) COMMENT 'User access code',
    role VARCHAR(20)
) ENGINE=InnoDB;

-- Organiser Table
CREATE TABLE IF NOT EXISTS organisers(
    organiser_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    access_code VARCHAR(20) COMMENT 'Organiser access code',
    username VARCHAR(100) COMMENT 'Organiser Username'
) ENGINE=InnoDB;

-- Navigations Table
CREATE TABLE IF NOT EXISTS navigations (
    navigation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT 'Street name (e.g., Food & Drinks, Wellness)',
    description TEXT COMMENT 'Street description',
    svg_data TEXT COMMENT 'SVG data',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB;

-- Organisations Table
CREATE TABLE IF NOT EXISTS organisations (
    organisation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id VARCHAR(50) UNIQUE COMMENT 'Business ID/business block ID',
    name VARCHAR(100) NOT NULL COMMENT 'Organisation name',
    description TEXT COMMENT 'Organisation description',
    organisation_organiser_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (organisation_organiser_id) REFERENCES organisers(organiser_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Map Blocks Table
CREATE TABLE IF NOT EXISTS map_blocks (
    block_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    NS VARCHAR(2) NOT NULL COMMENT 'Main Street position (00-99)',
    NR VARCHAR(2) COMMENT 'Secondary Road position (00-99)',
    NL VARCHAR(2) COMMENT 'Tertiary Lane position (00-99)',
    block_type ENUM('Label', 'Navigation', 'Organisation') NOT NULL COMMENT 'Block type',
    current_navigation_id BIGINT NOT NULL COMMENT 'Current street this block belongs to',
    target_navigation_id BIGINT COMMENT 'Target street (only for Navigation type)',
    organisation_id BIGINT COMMENT 'Organisation (only for Organisation type)',
    position VARCHAR(10) NOT NULL COMMENT 'Full position code (NS+NR+NL)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (current_navigation_id) REFERENCES navigations(navigation_id) ON DELETE CASCADE,
    FOREIGN KEY (target_navigation_id) REFERENCES navigations(navigation_id) ON DELETE SET NULL,
    FOREIGN KEY (organisation_id) REFERENCES organisations(organisation_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Panel Content Table
CREATE TABLE IF NOT EXISTS panel_content (
    content_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organisation_id BIGINT NOT NULL UNIQUE COMMENT 'Organisation FK (1:1)',
    svg_data TEXT COMMENT 'SVG data',
    main_text_title VARCHAR(100) COMMENT 'Main text title',
    main_text_content TEXT COMMENT 'Main text content',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (organisation_id) REFERENCES organisations(organisation_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Panel Link Table
CREATE TABLE IF NOT EXISTS panel_link (
    link_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organisation_id BIGINT NOT NULL COMMENT 'Organisation FK (1:N)',
    link_type VARCHAR(50) NOT NULL COMMENT 'Link type (instagram, facebook...)',
    link_description TEXT COMMENT 'Link description',
    link_url VARCHAR(500) COMMENT 'Link URL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (organisation_id) REFERENCES organisations(organisation_id) ON DELETE CASCADE,
    INDEX idx_organisation (organisation_id)
) ENGINE=InnoDB;

-- Panel Info Table
CREATE TABLE IF NOT EXISTS panel_info (
    info_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organisation_id BIGINT NOT NULL UNIQUE COMMENT 'Organisation FK (1:1)',
    info_text TEXT NOT NULL COMMENT 'Info text content',
    info_category VARCHAR(50) NOT NULL COMMENT 'Info category (address, time...)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (organisation_id) REFERENCES organisations(organisation_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Panel Promos Table
CREATE TABLE IF NOT EXISTS panel_promos (
    promo_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organisation_id BIGINT NOT NULL COMMENT 'Organisation FK (1:N)',
    promo_text TEXT NOT NULL COMMENT 'Promo content',
    promo_type VARCHAR(50) COMMENT 'Promo type (Weekly, Daily...)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (organisation_id) REFERENCES organisations(organisation_id) ON DELETE CASCADE,
    INDEX idx_organisation (organisation_id)
) ENGINE=InnoDB;

--Resident LoginIn Table
Create Table if not exists customer_login(
    access_code varchar(20) comment 'The Access Code is CaRdiff*r0ck25$'
) ENGINE=InnoDB;

-- User Table
CREATE TABLE IF NOT EXISTS users(
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    access_code VARCHAR(20) UNIQUE NOT NULL COMMENT 'User access code',
    username VARCHAR(100) COMMENT 'Users Username',
    role VARCHAR(20) -- Added role for security reasons
    ) ENGINE=InnoDB;