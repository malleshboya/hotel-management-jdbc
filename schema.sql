CREATE DATABASE IF NOT EXISTS hotel_db;

USE hotel_db;

CREATE TABLE IF NOT EXISTS bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(50) NOT NULL,
    room_number INT NOT NULL,
    room_type VARCHAR(30) NOT NULL,
    number_of_days INT NOT NULL,
    total_amount DOUBLE NOT NULL
);
