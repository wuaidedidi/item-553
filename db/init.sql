-- Library Management System Database Initialization
-- Charset: UTF-8

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS library_db 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE library_db;

-- =====================================================
-- Table: sys_user (User)
-- =====================================================
DROP TABLE IF EXISTS `borrow_record`;
DROP TABLE IF EXISTS `book`;
DROP TABLE IF EXISTS `book_category`;
DROP TABLE IF EXISTS `sys_user`;

CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100),
    `phone` VARCHAR(20),
    `avatar` VARCHAR(255),
    `role` INT NOT NULL DEFAULT 2 COMMENT '0-Admin, 1-Librarian, 2-Reader',
    `status` INT NOT NULL DEFAULT 1 COMMENT '0-Disabled, 1-Active',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: book_category (Category)
-- =====================================================
CREATE TABLE `book_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(500),
    `sort_order` INT DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1 COMMENT '0-Disabled, 1-Active',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: book (Book)
-- =====================================================
CREATE TABLE `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `isbn` VARCHAR(20) UNIQUE,
    `title` VARCHAR(200) NOT NULL,
    `author` VARCHAR(100),
    `publisher` VARCHAR(100),
    `publish_date` DATE,
    `cover_image` VARCHAR(255),
    `description` TEXT,
    `category_id` BIGINT,
    `total_stock` INT DEFAULT 1,
    `available_stock` INT DEFAULT 1,
    `location` VARCHAR(50),
    `status` INT NOT NULL DEFAULT 1 COMMENT '0-Off shelf, 1-On shelf',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_isbn` (`isbn`),
    CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `book_category` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: borrow_record (Borrow Record)
-- =====================================================
CREATE TABLE `borrow_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `book_id` BIGINT NOT NULL,
    `borrow_date` DATETIME,
    `due_date` DATETIME,
    `return_date` DATETIME,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-Pending, 1-Borrowing, 2-Returned, 3-Overdue, 4-Rejected',
    `remark` VARCHAR(500),
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_book` (`book_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_borrow_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_borrow_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Initial Data: Users
-- Password: 123456 (BCrypt encoded with cost 10)
-- Hash generated using BCryptPasswordEncoder.encode("123456")
-- =====================================================
INSERT INTO `sys_user` (`username`, `password`, `email`, `phone`, `role`, `status`) VALUES
('admin', '$2a$10$rDmFN6YCjV.w7qSwCwIFeOfm/6LR0l/OZ.PWhKt6b5W6n0d/U.Jle', 'admin@library.com', '13800138000', 0, 1),
('librarian', '$2a$10$rDmFN6YCjV.w7qSwCwIFeOfm/6LR0l/OZ.PWhKt6b5W6n0d/U.Jle', 'librarian@library.com', '13800138001', 1, 1),
('reader1', '$2a$10$rDmFN6YCjV.w7qSwCwIFeOfm/6LR0l/OZ.PWhKt6b5W6n0d/U.Jle', 'reader1@library.com', '13800138002', 2, 1),
('reader2', '$2a$10$rDmFN6YCjV.w7qSwCwIFeOfm/6LR0l/OZ.PWhKt6b5W6n0d/U.Jle', 'reader2@library.com', '13800138003', 2, 1),
('zhangsan', '$2a$10$rDmFN6YCjV.w7qSwCwIFeOfm/6LR0l/OZ.PWhKt6b5W6n0d/U.Jle', 'zhangsan@library.com', '13800138004', 2, 1);

-- =====================================================
-- Initial Data: Categories
-- =====================================================
INSERT INTO `book_category` (`name`, `description`, `sort_order`, `status`) VALUES
('Computer Science', 'Programming, software engineering, algorithms, and computer systems', 1, 1),
('Literature', 'Novels, poetry, drama, and literary criticism', 2, 1),
('Science', 'Physics, chemistry, biology, and natural sciences', 3, 1),
('History', 'World history, regional history, and historical analysis', 4, 1),
('Philosophy', 'Classical and modern philosophical works', 5, 1),
('Economics', 'Economic theory, finance, and business management', 6, 1),
('Art', 'Fine arts, music, design, and art history', 7, 1),
('Education', 'Teaching methods, educational theory, and learning', 8, 1);

-- =====================================================
-- Initial Data: Books
-- =====================================================
INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `description`, `category_id`, `total_stock`, `available_stock`, `location`, `status`) VALUES
-- Computer Science Books
('978-0-13-468599-1', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', '2008-08-01', 'A handbook of agile software craftsmanship. Even bad code can function. But if code isn''t clean, it can bring a development organization to its knees.', 1, 5, 4, 'A-1-01', 1),
('978-0-201-63361-0', 'Design Patterns', 'Gang of Four', 'Addison-Wesley', '1994-10-31', 'Elements of Reusable Object-Oriented Software. A classic book about software design patterns.', 1, 3, 3, 'A-1-02', 1),
('978-0-596-51774-8', 'JavaScript: The Good Parts', 'Douglas Crockford', 'O''Reilly Media', '2008-05-01', 'Most programming languages contain good and bad parts, but JavaScript has more than its share of the bad.', 1, 4, 4, 'A-1-03', 1),
('978-1-59327-584-6', 'The Linux Command Line', 'William Shotts', 'No Starch Press', '2012-01-01', 'A complete introduction to Linux command line for beginners.', 1, 6, 5, 'A-1-04', 1),
('978-0-13-235088-4', 'Effective Java', 'Joshua Bloch', 'Addison-Wesley', '2017-12-27', 'The definitive guide to Java platform best practices, updated for Java 9.', 1, 4, 3, 'A-1-05', 1),

-- Literature Books
('978-0-06-112008-4', 'To Kill a Mockingbird', 'Harper Lee', 'J. B. Lippincott & Co.', '1960-07-11', 'A novel about the serious issues of rape and racial inequality narrated by a young girl.', 2, 8, 7, 'B-1-01', 1),
('978-0-7432-7356-5', '1984', 'George Orwell', 'Secker & Warburg', '1949-06-08', 'A dystopian social science fiction novel and cautionary tale about the dangers of totalitarianism.', 2, 6, 5, 'B-1-02', 1),
('978-0-14-028329-7', 'Pride and Prejudice', 'Jane Austen', 'T. Egerton', '1813-01-28', 'A romantic novel of manners that follows the character development of Elizabeth Bennet.', 2, 5, 5, 'B-1-03', 1),
('978-0-14-243723-0', 'The Great Gatsby', 'F. Scott Fitzgerald', 'Charles Scribner''s Sons', '1925-04-10', 'A novel set in the Jazz Age on Long Island, near New York City.', 2, 4, 4, 'B-1-04', 1),

-- Science Books
('978-0-553-38016-3', 'A Brief History of Time', 'Stephen Hawking', 'Bantam Dell', '1988-04-01', 'A landmark volume in science writing by one of the great minds of our time.', 3, 5, 4, 'C-1-01', 1),
('978-0-06-093546-7', 'The Selfish Gene', 'Richard Dawkins', 'Oxford University Press', '1976-01-01', 'A book on evolution centered on the gene as the principal unit of selection.', 3, 3, 3, 'C-1-02', 1),
('978-0-393-31604-0', 'Cosmos', 'Carl Sagan', 'Random House', '1980-01-01', 'A popular science book that explores the universe and humanity''s place in it.', 3, 4, 3, 'C-1-03', 1),

-- History Books
('978-0-14-028273-3', 'Sapiens: A Brief History of Humankind', 'Yuval Noah Harari', 'Harper', '2015-02-10', 'A brief history of humankind from the Stone Age up to the twenty-first century.', 4, 6, 5, 'D-1-01', 1),
('978-0-06-093638-9', 'Guns, Germs, and Steel', 'Jared Diamond', 'W. W. Norton', '1997-01-01', 'The fates of human societies and how geography and environment shaped history.', 4, 4, 4, 'D-1-02', 1),

-- Philosophy Books
('978-0-14-044913-6', 'Meditations', 'Marcus Aurelius', 'Penguin Classics', '0180-01-01', 'Personal writings by the Roman Emperor Marcus Aurelius on Stoic philosophy.', 5, 5, 5, 'E-1-01', 1),
('978-0-19-283426-4', 'The Republic', 'Plato', 'Oxford University Press', '0001-01-01', 'A Socratic dialogue concerning justice, the order and character of the just city-state.', 5, 3, 3, 'E-1-02', 1),

-- Economics Books
('978-0-553-10269-1', 'The Wealth of Nations', 'Adam Smith', 'W. Strahan and T. Cadell', '1776-03-09', 'An inquiry into the nature and causes of the wealth of nations.', 6, 4, 4, 'F-1-01', 1),
('978-0-06-251258-8', 'Freakonomics', 'Steven Levitt', 'William Morrow', '2005-04-12', 'A rogue economist explores the hidden side of everything.', 6, 5, 4, 'F-1-02', 1);

-- =====================================================
-- Initial Data: Borrow Records
-- =====================================================
INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_date`, `due_date`, `return_date`, `status`, `remark`) VALUES
(3, 1, NOW() - INTERVAL 5 DAY, NOW() + INTERVAL 25 DAY, NULL, 1, 'First borrow'),
(3, 6, NOW() - INTERVAL 10 DAY, NOW() + INTERVAL 20 DAY, NOW() - INTERVAL 2 DAY, 2, 'Returned on time'),
(4, 2, NOW() - INTERVAL 3 DAY, NOW() + INTERVAL 27 DAY, NULL, 1, NULL),
(5, 10, NOW() - INTERVAL 7 DAY, NOW() + INTERVAL 23 DAY, NULL, 1, 'Science book for research'),
(3, 13, NOW() - INTERVAL 1 DAY, NOW() + INTERVAL 29 DAY, NULL, 0, 'Waiting for approval');

-- Update available stock for borrowed books
UPDATE `book` SET `available_stock` = `available_stock` - 1 WHERE `id` IN (1, 2, 10);
