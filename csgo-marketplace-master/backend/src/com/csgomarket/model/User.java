package com.csgomarket.model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private Long id;
    private String username;
    private String email;
    private String password;  
    private List<Item> cart;
    private List<Order> orders;  

    public User(Long id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.cart = new ArrayList<>();
        this.orders = new ArrayList<>();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public List<Item> getCart() { return cart; }
    public List<Order> getOrders() { return orders; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }

    public void addToCart(Item item) { cart.add(item); }
    public void removeFromCart(Item item) { cart.remove(item); }
    public void clearCart() { cart.clear(); }
    
    public void addOrder(Order order) { orders.add(order); }
}