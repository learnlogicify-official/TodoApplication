-- Database setup script for Todo Application
-- Run this script in MySQL to create the database and table

-- Create database
CREATE DATABASE IF NOT EXISTS todoapp;
USE todoapp;

-- Create todos table
CREATE TABLE IF NOT EXISTS todos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert sample data
INSERT INTO todos (title, description, completed) VALUES
('Learn Java Swing', 'Study Java Swing components and event handling', FALSE),
('Setup MySQL Database', 'Configure MySQL database for the todo app', TRUE),
('Create GUI Interface', 'Design and implement the main application window', FALSE),
('Test Application', 'Perform comprehensive testing of all features', FALSE);

-- Verify the setup
SELECT * FROM todos;

