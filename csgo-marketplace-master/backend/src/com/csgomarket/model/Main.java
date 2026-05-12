package com.csgomarket.model;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private static List<Item> items = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        initializeItems();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", new StaticHandler());
        server.createContext("/api/items", new ItemsHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/login", new LoginHandler());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n🛑 Остановка сервера...");
            DatabaseHelper.closeConnection();
        }));

        System.out.println("🚀 CS:GO Marketplace запущен: http://localhost:8080");
        System.out.println("📝 Регистрация: POST /api/register");
        System.out.println("🔐 Вход: POST /api/login");
        System.out.println("📦 Товары: GET /api/items");
        System.out.println("\n💡 Убедитесь, что PostgreSQL запущен!");
        server.start();
    }

    // ==================== ОБРАБОТЧИК РЕГИСТРАЦИИ ====================
    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String body = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining());

            try {
                String username = extractJsonValue(body, "username");
                String email = extractJsonValue(body, "email");
                String password = extractJsonValue(body, "password");

                if (username == null || email == null || password == null) {
                    sendResponse(exchange, 400, "{\"error\":\"All fields are required\"}");
                    return;
                }

                if (username.length() < 3) {
                    sendResponse(exchange, 400, "{\"error\":\"Username must be at least 3 characters\"}");
                    return;
                }

                if (password.length() < 4) {
                    sendResponse(exchange, 400, "{\"error\":\"Password must be at least 4 characters\"}");
                    return;
                }

                if (!email.contains("@") || !email.contains(".")) {
                    sendResponse(exchange, 400, "{\"error\":\"Invalid email format\"}");
                    return;
                }

                User newUser = DatabaseHelper.registerUser(username, email, password);

                if (newUser == null) {
                    sendResponse(exchange, 400, "{\"error\":\"Username or email already exists\"}");
                    return;
                }

                String response = String.format(
                    "{\"message\":\"User registered successfully\",\"userId\":%d,\"username\":\"%s\",\"email\":\"%s\"}",
                    newUser.getId(), newUser.getUsername(), newUser.getEmail()
                );
                sendResponse(exchange, 200, response);

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\":\"Internal server error\"}");
            }
        }
    }

    // ==================== ОБРАБОТЧИК ВХОДА ====================
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String body = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining());

            try {
                String username = extractJsonValue(body, "username");
                String password = extractJsonValue(body, "password");

                if (username == null || password == null) {
                    sendResponse(exchange, 400, "{\"error\":\"Username and password required\"}");
                    return;
                }

                User user = DatabaseHelper.loginUser(username, password);

                if (user == null) {
                    sendResponse(exchange, 401, "{\"error\":\"Invalid username or password\"}");
                    return;
                }

                String response = String.format(
                    "{\"message\":\"Login successful\",\"userId\":%d,\"username\":\"%s\",\"email\":\"%s\"}",
                    user.getId(), user.getUsername(), user.getEmail()
                );
                sendResponse(exchange, 200, response);

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\":\"Internal server error\"}");
            }
        }
    }

    // ==================== ОБРАБОТЧИК ТОВАРОВ ====================
    static class ItemsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCorsHeaders(exchange);
            
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            StringBuilder response = new StringBuilder("[\n");
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                response.append(String.format(
                    "  {\"id\": %d, \"name\": \"%s\", \"category\": \"%s\", \"quality\": \"%s\", \"price\": %.2f}",
                    item.getId(), item.getName(), item.getCategory(), item.getQuality(), item.getPrice()
                ));
                if (i < items.size() - 1) response.append(",");
                response.append("\n");
            }
            response.append("]");

            sendResponse(exchange, 200, response.toString());
        }
    }

    // ==================== ОБРАБОТЧИК СТАТИЧЕСКИХ ФАЙЛОВ ====================
    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            if (path.equals("/")) {
                path = "/index.html";
            }

            // Укажите ПОЛНЫЙ путь к папке frontend на вашем компьютере
            String basePath = "C:\\Users\\ignat\\Desktop\\учеба\\csgo-marketplace-master\\frontend";
            File file = new File(basePath + path);

            System.out.println("🔍 Ищу файл: " + file.getAbsolutePath());

            if (file.exists() && !file.isDirectory()) {
                byte[] bytes = Files.readAllBytes(file.toPath());
                String contentType = getContentType(path);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
                System.out.println("✅ Файл найден: " + path);
            } else {
                String response = "404 - File not found: " + path;
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                System.out.println("❌ Файл НЕ НАЙДЕН: " + file.getAbsolutePath());
            }
        }

        private String getContentType(String path) {
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            if (path.endsWith(".html")) return "text/html";
            return "text/plain";
        }
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ====================
    
    private static void setCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private static String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;
        
        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;
        
        int startIdx = colonIndex + 1;
        while (startIdx < json.length() && (json.charAt(startIdx) == ' ' || json.charAt(startIdx) == '\t')) {
            startIdx++;
        }
        
        if (startIdx >= json.length()) return null;
        
        if (json.charAt(startIdx) == '"') {
            int endQuote = json.indexOf("\"", startIdx + 1);
            if (endQuote == -1) return null;
            return json.substring(startIdx + 1, endQuote);
        } else {
            int endIdx = startIdx;
            while (endIdx < json.length() && 
                   (Character.isDigit(json.charAt(endIdx)) || 
                    json.charAt(endIdx) == '.' || 
                    json.charAt(endIdx) == '-' || 
                    json.charAt(endIdx) == 'e' || 
                    json.charAt(endIdx) == 'E')) {
                endIdx++;
            }
            if (endIdx == startIdx) return null;
            return json.substring(startIdx, endIdx);
        }
    }

    private static void initializeItems() {
        items.add(new Item(1L, "Нож | Стилет", "knife", "covert", 2500.0));
        items.add(new Item(2L, "AK-47 | Красная линия", "rifle", "classified", 1800.0));
        items.add(new Item(3L, "Перчатки | Кровавая паутина", "gloves", "covert", 3200.0));
        items.add(new Item(4L, "Desert Eagle | Мрак", "pistol", "mil-spec", 850.0));
        items.add(new Item(5L, "M4A4 | Зверь внутри", "rifle", "classified", 2100.0));
        items.add(new Item(6L, "MP9 | Розовый дастер", "smg", "industrial", 450.0));
        items.add(new Item(7L, "Нож | Бабочка", "knife", "covert", 4500.0));
        items.add(new Item(8L, "AWP | Драконья огнедышащая", "rifle", "covert", 3800.0));
    }
}