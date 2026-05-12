package com.csgomarket.model;

import java.sql.*;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/csgo_marketplace";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "5432";
    
    private static Connection connection = null;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("✅ Подключение к PostgreSQL установлено!");
                createTables();
            } catch (ClassNotFoundException e) {
                System.out.println("❌ Драйвер PostgreSQL не найден!");
                e.printStackTrace();
            }
        }
        return connection;
    }
    
    private static void createTables() {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
        """;
        
        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(createUsersTable);
            System.out.println("✅ Таблицы созданы/проверены");
        } catch (SQLException e) {
            System.out.println("❌ Ошибка создания таблиц: " + e.getMessage());
        }
    }
    
    public static User registerUser(String username, String email, String password) {
        System.out.println("📝 Регистрация: " + username + ", " + email);
        
        String hashedPassword = AuthHelper.hashPassword(password);
        if (hashedPassword == null) {
            System.out.println("❌ Ошибка хеширования пароля");
            return null;
        }
        
        String sql = "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?) RETURNING id";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, hashedPassword);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Long userId = rs.getLong(1);
                System.out.println("✅ Пользователь зарегистрирован: " + username + " (ID: " + userId + ")");
                return new User(userId, username, email, hashedPassword);
            }
        } catch (SQLException e) {
            System.out.println("❌ Ошибка SQL: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public static User loginUser(String username, String password) {
        System.out.println("🔐 Вход: " + username);
        
        String sql = "SELECT id, username, email, password_hash FROM users WHERE username = ?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (AuthHelper.checkPassword(password, storedHash)) {
                    Long id = rs.getLong("id");
                    String email = rs.getString("email");
                    System.out.println("✅ Пользователь вошел: " + username);
                    return new User(id, username, email, storedHash);
                } else {
                    System.out.println("❌ Неверный пароль");
                }
            } else {
                System.out.println("❌ Пользователь не найден: " + username);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static User getUserById(Long id) {
        String sql = "SELECT id, username, email, password_hash FROM users WHERE id = ?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String username = rs.getString("username");
                String email = rs.getString("email");
                String passwordHash = rs.getString("password_hash");
                return new User(id, username, email, passwordHash);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔌 Соединение с БД закрыто");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}