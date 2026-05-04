-- =============================================
-- PC Store Database Initialization Script
-- =============================================

-- Create database
CREATE DATABASE IF NOT EXISTS pc_store DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pc_store;

-- =============================================
-- 1. User table
-- =============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `nickname` VARCHAR(50),
    `email` VARCHAR(100),
    `phone` VARCHAR(20),
    `avatar` VARCHAR(500),
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 2. Category table
-- =============================================
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `icon` VARCHAR(500),
    `sort_order` INT NOT NULL DEFAULT 0,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 3. Product table
-- =============================================
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(200) NOT NULL,
    `category_id` BIGINT NOT NULL,
    `price` DECIMAL(10, 2) NOT NULL,
    `original_price` DECIMAL(10, 2),
    `image` VARCHAR(500),
    `description` TEXT,
    `stock` INT NOT NULL DEFAULT 0,
    `sales` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1=on sale 0=off sale',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category_id`),
    INDEX `idx_status` (`status`),
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 4. Product specification table (key-value)
-- =============================================
CREATE TABLE IF NOT EXISTS `product_spec` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL,
    `spec_key` VARCHAR(100) NOT NULL,
    `spec_value` VARCHAR(500) NOT NULL,
    PRIMARY KEY (`id`),
    INDEX `idx_product` (`product_id`),
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 5. Address table
-- =============================================
CREATE TABLE IF NOT EXISTS `address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `phone` VARCHAR(20) NOT NULL,
    `province` VARCHAR(50) NOT NULL,
    `city` VARCHAR(50) NOT NULL,
    `district` VARCHAR(50) NOT NULL,
    `street` VARCHAR(100),
    `detail_address` VARCHAR(200) NOT NULL,
    `is_default` TINYINT NOT NULL DEFAULT 0,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_user` (`user_id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 6. Cart item table
-- =============================================
CREATE TABLE IF NOT EXISTS `cart_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL DEFAULT 1,
    `is_selected` TINYINT NOT NULL DEFAULT 1,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 7. Favorite table
-- =============================================
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 8. Order table
-- =============================================
CREATE TABLE IF NOT EXISTS `order_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `order_number` VARCHAR(50) NOT NULL UNIQUE,
    `address_snapshot` JSON NOT NULL COMMENT 'Address snapshot at order time',
    `payment_method` VARCHAR(20) NOT NULL,
    `subtotal` DECIMAL(10, 2) NOT NULL,
    `shipping_fee` DECIMAL(10, 2) NOT NULL DEFAULT 10.00,
    `total` DECIMAL(10, 2) NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_user` (`user_id`),
    INDEX `idx_order_number` (`order_number`),
    INDEX `idx_status` (`status`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 9. Order item table
-- =============================================
CREATE TABLE IF NOT EXISTS `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `product_name` VARCHAR(200) NOT NULL,
    `product_image` VARCHAR(500),
    `price` DECIMAL(10, 2) NOT NULL,
    `quantity` INT NOT NULL,
    PRIMARY KEY (`id`),
    INDEX `idx_order` (`order_id`),
    FOREIGN KEY (`order_id`) REFERENCES `order_info`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =============================================
-- Initial data
-- =============================================

-- Categories
INSERT INTO `category` (`id`, `name`, `sort_order`) VALUES
(1, 'Monitor', 1),
(2, 'Graphics Card', 2),
(3, 'CPU', 3),
(4, 'RAM', 4),
(5, 'Storage', 5),
(6, 'Case', 6),
(7, 'Power Supply', 7);

-- Products (matching 16 hardcoded items in Android App)
INSERT INTO `product` (`id`, `name`, `category_id`, `price`, `image`, `description`, `stock`, `sales`, `status`) VALUES
(1,  'ASUS ROG Swift PG27UQ',        1, 799.99,  NULL, '27-inch 4K UHD HDR Gaming Monitor, 144Hz, G-SYNC', 50, 120, 1),
(2,  'LG UltraGear 27GN950-B',      1, 599.99,  NULL, '27-inch 4K UHD Nano IPS Gaming Monitor, 144Hz', 80, 200, 1),
(3,  'Samsung Odyssey G9',           1, 1299.99, NULL, '49-inch Dual QHD Curved Gaming Monitor, 240Hz', 30, 85, 1),
(4,  'Dell Alienware AW3423DW',      1, 1099.99, NULL, '34-inch QD-OLED Curved Gaming Monitor, 175Hz', 40, 150, 1),
(5,  'NVIDIA GeForce RTX 4090',      2, 1599.99, NULL, '24GB GDDR6X, Ada Lovelace Architecture', 25, 300, 1),
(6,  'AMD Radeon RX 7900 XTX',       2, 999.99,  NULL, '24GB GDDR6, RDNA 3 Architecture', 35, 180, 1),
(7,  'NVIDIA GeForce RTX 4080',      2, 1199.99, NULL, '16GB GDDR6X, Ada Lovelace Architecture', 45, 250, 1),
(8,  'AMD Radeon RX 7800 XT',        2, 549.99,  NULL, '16GB GDDR6, RDNA 3 Architecture', 60, 220, 1),
(9,  'Intel Core i9-13900K',         3, 589.99,  NULL, '24 Cores, 32 Threads, Up to 5.8GHz', 70, 400, 1),
(10, 'AMD Ryzen 9 7950X',            3, 699.99,  NULL, '16 Cores, 32 Threads, Up to 5.7GHz, Zen 4', 55, 350, 1),
(11, 'Intel Core i7-13700K',         3, 429.99,  NULL, '16 Cores, 24 Threads, Up to 5.4GHz', 90, 500, 1),
(12, 'AMD Ryzen 7 7800X3D',          3, 449.99,  NULL, '8 Cores, 16 Threads, 3D V-Cache, Up to 5.0GHz', 65, 450, 1),
(13, 'Corsair Vengeance DDR5 32GB',  4, 149.99,  NULL, 'DDR5-5600MHz, CL36, 2x16GB Kit', 200, 600, 1),
(14, 'Samsung 990 PRO 2TB NVMe SSD', 5, 249.99,  NULL, 'PCIe 4.0 NVMe M.2 SSD, 7450MB/s Read', 150, 700, 1),
(15, 'NZXT H9 Flow Case',            6, 159.99,  NULL, 'Mid-Tower ATX Case, Tempered Glass, Airflow', 100, 300, 1),
(16, 'Corsair RM1000e PSU',          7, 179.99,  NULL, '1000W 80+ Gold, Fully Modular', 80, 250, 1);

-- Default test users (password is BCrypt encrypted "123456")
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `phone`, `role`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Admin', '13800000000', 'ADMIN'),
(2, 'test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Test User', '13800138000', 'USER');

-- Default address for test user
INSERT INTO `address` (`user_id`, `name`, `phone`, `province`, `city`, `district`, `street`, `detail_address`, `is_default`) VALUES
(2, 'John Doe', '13800138000', 'Beijing', 'Beijing', 'Haidian District', 'Zhongguancun Street', 'Building 1, Room 101', 1);
