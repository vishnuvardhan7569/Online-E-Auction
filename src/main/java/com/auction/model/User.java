package com.auction.model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private int userId;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private UserType userType;
    private double balance;
    private List<Item> listedItems;
    private List<Bid> bids;

    public enum UserType {
        BUYER, SELLER, BOTH
    }

    public User(int userId, String username, String password, String email, String fullName, UserType userType) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.fullName = fullName;
        this.userType = userType;
        this.balance = 0.0;
        this.listedItems = new ArrayList<>();
        this.bids = new ArrayList<>();
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public UserType getUserType() { return userType; }
    public void setUserType(UserType userType) { this.userType = userType; }
    
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    
    public List<Item> getListedItems() { return listedItems; }
    public void setListedItems(List<Item> listedItems) { this.listedItems = listedItems; }
    
    public List<Bid> getBids() { return bids; }
    public void setBids(List<Bid> bids) { this.bids = bids; }

    // Business methods
    public void addItem(Item item) {
        if (userType == UserType.SELLER || userType == UserType.BOTH) {
            listedItems.add(item);
        }
    }

    public void placeBid(Bid bid) {
        if (userType == UserType.BUYER || userType == UserType.BOTH) {
            bids.add(bid);
        }
    }

    public void updateBalance(double amount) {
        this.balance += amount;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", userType=" + userType +
                ", balance=" + balance +
                '}';
    }
}
