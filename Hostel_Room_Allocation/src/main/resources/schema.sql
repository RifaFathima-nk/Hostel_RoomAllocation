CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STUDENT', 'PARENT') NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    department VARCHAR(100),
    admin_message VARCHAR(255),
    linked_student_username VARCHAR(50),
    status ENUM('PENDING', 'APPROVED') NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE IF NOT EXISTS rooms (
    room_no VARCHAR(20) PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    occupancy INT DEFAULT 0,
    status ENUM('AVAILABLE', 'FULL') DEFAULT 'AVAILABLE'
);

CREATE TABLE IF NOT EXISTS requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    preferred_type VARCHAR(20) NOT NULL,
    admin_message VARCHAR(255),
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS allocations (
    allocation_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    room_no VARCHAR(20) NOT NULL,
    allocation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_no) REFERENCES rooms(room_no) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS complaints (
    complaint_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    description TEXT NOT NULL,
    admin_reply VARCHAR(255),
    status ENUM('PENDING', 'RESOLVED') DEFAULT 'PENDING',
    date_submitted TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    status ENUM('PENDING', 'PAID') DEFAULT 'PENDING',
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert default admin if not exists
INSERT IGNORE INTO users (username, password, role, full_name, email, status)
VALUES ('admin', 'admin', 'ADMIN', 'System Administrator', 'admin@hostel.com', 'APPROVED');

CREATE TABLE IF NOT EXISTS leaves (
    leave_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT NOT NULL,
    status ENUM('PENDING', 'PENDING_PARENT', 'PENDING_ADMIN', 'APPROVED', 'REJECTED') DEFAULT 'PENDING_PARENT',
    admin_reply VARCHAR(255),
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS alerts (
    alert_id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    target_group ENUM('ALL', 'STUDENTS', 'STAFF', 'PARENTS') NOT NULL,
    priority ENUM('NORMAL', 'HIGH', 'EMERGENCY') DEFAULT 'NORMAL',
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE
);
