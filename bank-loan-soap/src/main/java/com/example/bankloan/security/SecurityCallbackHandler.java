package com.example.bankloan.security;

import org.springframework.stereotype.Component;

import org.springframework.ws.soap.security.wss4j2.callback.SimplePasswordValidationCallbackHandler;

import java.util.Properties;

// [FEATURE 4] Security: A class that checks username and password
@Component
public class SecurityCallbackHandler extends SimplePasswordValidationCallbackHandler {

    public SecurityCallbackHandler() {
// In real-world, these are read from the database
// Here we define two users: admin/admin123 and user/user123
        Properties users = new Properties();
        users.setProperty("admin", "admin123");
        users.setProperty("user", "user123");

        setUsers(users);
    }
}