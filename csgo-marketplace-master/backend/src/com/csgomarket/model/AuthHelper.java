package com.csgomarket.model;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class AuthHelper {
    
    // Хеширование пароля с солью
    public static String hashPassword(String password) {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);
            
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes());
            
            String saltStr = Base64.getEncoder().encodeToString(salt);
            String hashStr = Base64.getEncoder().encodeToString(hashedPassword);
            return saltStr + ":" + hashStr;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Проверка пароля
    public static boolean checkPassword(String password, String storedHash) {
        try {
            String[] parts = storedHash.split(":");
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] hash = Base64.getDecoder().decode(parts[1]);
            
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] testHash = md.digest(password.getBytes());
            
            return MessageDigest.isEqual(hash, testHash);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Регистрация (через базу данных)
    public static User register(String username, String email, String password) {
        return DatabaseHelper.registerUser(username, email, password);
    }
    
    // Вход (через базу данных)
    public static User login(String username, String password) {
        return DatabaseHelper.loginUser(username, password);
    }
    
    // Получить пользователя по ID
    public static User getUserById(Long id) {
        return DatabaseHelper.getUserById(id);
    }
}