package com.hostel;

import com.hostel.dao.UserDAO;
import com.hostel.model.User;

public class TestDB {
    public static void main(String[] args) {
        System.out.println("Starting test...");
        UserDAO userDAO = new UserDAO();
        User u = new User();
        u.setUsername("testuser99");
        u.setPassword("pass");
        u.setFullName("Test User");
        u.setEmail("test99@test.com");
        u.setPhone("12345");
        u.setAddress("Test Addr");
        
        System.out.println("Registering user...");
        boolean success = userDAO.registerStudent(u);
        System.out.println("Registration success: " + success);
        System.exit(0);
    }
}
