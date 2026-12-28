-- =============================================================================
-- SMART LOCAL TOURISM BUSINESS PORTAL - MySQL 8 Database Schema
-- Database: smart_tourism_portal
-- Architecture: Normalized relational schema designed for multi-state expansion
-- =============================================================================

CREATE DATABASE IF NOT EXISTS smart_tourism_portal
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_tourism_portal;

-- Disable FK checks temporarily for clean re-runs if needed
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS business_images;
DROP TABLE IF EXISTS businesses;
DROP TABLE IF EXISTS business_categories;
DROP TABLE IF EXISTS destinations;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- -----------------------------------------------------------------------------
-- 1. USERS
-- Stores tourists, business owners, and administrators
-- -----------------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL COMMENT 'TOURIST, BUSINESS_OWNER, ADMIN',
    city VARCHAR(80),
    state VARCHAR(80) DEFAULT 'Karnataka',
    bio VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role),
    INDEX idx_users_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 2. DESTINATIONS
-- Supports multi-state expansion via state & country columns
-- -----------------------------------------------------------------------------
CREATE TABLE destinations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    district VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL DEFAULT 'Karnataka',
    country VARCHAR(100) NOT NULL DEFAULT 'India',
    category VARCHAR(50) NOT NULL COMMENT 'HERITAGE, HILL_STATION, BEACH, WILDLIFE, WATERFALL, PILGRIMAGE, CITY, ADVENTURE',
    description TEXT NOT NULL,
    location VARCHAR(255) NOT NULL,
    best_time_to_visit VARCHAR(120),
    attractions TEXT,
    image_url VARCHAR(500),
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_destinations_name_state UNIQUE (name, state),
    INDEX idx_destinations_state_district (state, district),
    INDEX idx_destinations_category (category),
    INDEX idx_destinations_featured (featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 3. BUSINESS_CATEGORIES (lookup table managed by Admin)
-- -----------------------------------------------------------------------------
CREATE TABLE business_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    description VARCHAR(300),
    icon_name VARCHAR(50) DEFAULT 'compass',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_business_categories_name UNIQUE (name),
    CONSTRAINT uk_business_categories_slug UNIQUE (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 4. BUSINESSES
-- Approval required before appearing in public search results
-- -----------------------------------------------------------------------------
CREATE TABLE businesses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    owner_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    description TEXT NOT NULL,
    address VARCHAR(300) NOT NULL,
    contact_number VARCHAR(20) NOT NULL,
    email VARCHAR(150) NOT NULL,
    base_price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    price_unit VARCHAR(40) NOT NULL DEFAULT 'per night',
    website VARCHAR(255),
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, APPROVED, REJECTED',
    rejection_reason VARCHAR(500),
    average_rating DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
    review_count INT NOT NULL DEFAULT 0,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_businesses_owner FOREIGN KEY (owner_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_businesses_category FOREIGN KEY (category_id) REFERENCES business_categories (id) ON DELETE RESTRICT,
    CONSTRAINT fk_businesses_destination FOREIGN KEY (destination_id) REFERENCES destinations (id) ON DELETE RESTRICT,
    INDEX idx_businesses_owner (owner_id),
    INDEX idx_businesses_category (category_id),
    INDEX idx_businesses_destination (destination_id),
    INDEX idx_businesses_status (approval_status),
    INDEX idx_businesses_rating (average_rating),
    INDEX idx_businesses_price (base_price),
    INDEX idx_businesses_featured (featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 5. BUSINESS_IMAGES
-- Stores file references only (no binary BLOBs in database)
-- -----------------------------------------------------------------------------
CREATE TABLE business_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    alt_text VARCHAR(200),
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_business_images_business FOREIGN KEY (business_id) REFERENCES businesses (id) ON DELETE CASCADE,
    INDEX idx_business_images_business (business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 6. SERVICES
-- Offerings provided by a tourism business
-- -----------------------------------------------------------------------------
CREATE TABLE services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(600),
    price DECIMAL(10, 2) NOT NULL,
    price_unit VARCHAR(40) NOT NULL DEFAULT 'per person',
    duration VARCHAR(80),
    max_capacity INT NOT NULL DEFAULT 10,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_services_business FOREIGN KEY (business_id) REFERENCES businesses (id) ON DELETE CASCADE,
    INDEX idx_services_business (business_id),
    INDEX idx_services_price (price),
    INDEX idx_services_available (available)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 7. BOOKINGS
-- No fake payment fields; supports real booking request lifecycle
-- -----------------------------------------------------------------------------
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(32) NOT NULL,
    tourist_id BIGINT NOT NULL,
    business_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    booking_date DATE NOT NULL,
    guests INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    special_requests VARCHAR(600),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, CONFIRMED, REJECTED, CANCELLED, COMPLETED',
    owner_note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_bookings_reference UNIQUE (booking_reference),
    CONSTRAINT fk_bookings_tourist FOREIGN KEY (tourist_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_business FOREIGN KEY (business_id) REFERENCES businesses (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_service FOREIGN KEY (service_id) REFERENCES services (id) ON DELETE RESTRICT,
    INDEX idx_bookings_tourist (tourist_id),
    INDEX idx_bookings_business (business_id),
    INDEX idx_bookings_status (status),
    INDEX idx_bookings_date (booking_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 8. REVIEWS
-- One review per COMPLETED booking enforced via unique constraint on booking_id
-- -----------------------------------------------------------------------------
CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    tourist_id BIGINT NOT NULL,
    business_id BIGINT NOT NULL,
    rating INT NOT NULL,
    title VARCHAR(150),
    comment TEXT NOT NULL,
    approved BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_reviews_booking UNIQUE (booking_id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_tourist FOREIGN KEY (tourist_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reviews_business FOREIGN KEY (business_id) REFERENCES businesses (id) ON DELETE CASCADE,
    INDEX idx_reviews_business (business_id),
    INDEX idx_reviews_tourist (tourist_id),
    INDEX idx_reviews_approved (approved)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 9. FAVORITES
-- Tourists can bookmark approved tourism businesses
-- -----------------------------------------------------------------------------
CREATE TABLE favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tourist_id BIGINT NOT NULL,
    business_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_favorites_tourist_business UNIQUE (tourist_id, business_id),
    CONSTRAINT fk_favorites_tourist FOREIGN KEY (tourist_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_favorites_business FOREIGN KEY (business_id) REFERENCES businesses (id) ON DELETE CASCADE,
    INDEX idx_favorites_tourist (tourist_id),
    INDEX idx_favorites_business (business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 10. NOTIFICATIONS
-- In-app notifications for bookings, approvals, and reviews
-- -----------------------------------------------------------------------------
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(600) NOT NULL,
    type VARCHAR(30) NOT NULL COMMENT 'BOOKING, APPROVAL, REVIEW, SYSTEM',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    link_url VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read),
    INDEX idx_notifications_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
