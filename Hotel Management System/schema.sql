CREATE DATABASE hotel_management_system;
USE hotel_management_system;
CREATE TABLE IF NOT EXISTS rooms (
    room_no INT PRIMARY KEY,
    room_type TINYINT NOT NULL,
    is_booked BOOLEAN NOT NULL DEFAULT FALSE,

    guest1_name VARCHAR(100),
    guest1_contact VARCHAR(20),
    guest1_gender VARCHAR(10),

    guest2_name VARCHAR(100),
    guest2_contact VARCHAR(20),
    guest2_gender VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS food_orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_no INT NOT NULL,
    item_no INT NOT NULL,
    item_name VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    price FLOAT NOT NULL,

    FOREIGN KEY(room_no) REFERENCES rooms(room_no)
);
INSERT INTO rooms(room_no, room_type)
VALUES
(1,1),(2,1),(3,1),(4,1),(5,1),(6,1),(7,1),(8,1),(9,1),(10,1),

(11,2),(12,2),(13,2),(14,2),(15,2),(16,2),(17,2),(18,2),(19,2),(20,2),
(21,2),(22,2),(23,2),(24,2),(25,2),(26,2),(27,2),(28,2),(29,2),(30,2),

(31,3),(32,3),(33,3),(34,3),(35,3),(36,3),(37,3),(38,3),(39,3),(40,3),

(41,4),(42,4),(43,4),(44,4),(45,4),(46,4),(47,4),(48,4),(49,4),(50,4),
(51,4),(52,4),(53,4),(54,4),(55,4),(56,4),(57,4),(58,4),(59,4),(60,4);
SELECT *FROM rooms; 