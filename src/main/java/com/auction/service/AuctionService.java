package com.auction.service;

import com.auction.model.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class AuctionService {
    private List<User> users;
    private List<Item> items;
    private List<Bid> bids;
    private int nextUserId = 1;
    private int nextItemId = 1;
    private int nextBidId = 1;

    public AuctionService() {
        this.users = new ArrayList<>();
        this.items = new ArrayList<>();
        this.bids = new ArrayList<>();
        initializeSampleData();
    }

    // User Management
    public User registerUser(String username, String password, String email, String fullName, User.UserType userType) {
        // Check if username already exists
        if (users.stream().anyMatch(u -> u.getUsername().equals(username))) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User(nextUserId++, username, password, email, fullName, userType);
        users.add(user);
        return user;
    }

    public User authenticateUser(String username, String password) {
        return users.stream()
                   .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                   .findFirst()
                   .orElse(null);
    }

    public void updateUserBalance(int userId, double amount) {
        users.stream()
             .filter(u -> u.getUserId() == userId)
             .findFirst()
             .ifPresent(u -> u.updateBalance(amount));
    }

    // Item Management
    public Item createItem(String title, String description, double startingPrice, 
                          double reservePrice, LocalDateTime startTime, LocalDateTime endTime, 
                          User seller, String category) {
        if (seller.getUserType() == User.UserType.BUYER) {
            throw new IllegalArgumentException("Buyers cannot create items");
        }

        Item item = new Item(nextItemId++, title, description, startingPrice, reservePrice, 
                           startTime, endTime, seller, category);
        items.add(item);
        seller.addItem(item);
        return item;
    }

    public List<Item> getAllItems() {
        return new ArrayList<>(items);
    }

    public List<Item> getActiveItems() {
        return items.stream()
                   .filter(Item::isActive)
                   .collect(Collectors.toList());
    }

    public List<Item> getItemsByCategory(String category) {
        return items.stream()
                   .filter(item -> item.getCategory().equalsIgnoreCase(category))
                   .collect(Collectors.toList());
    }

    public List<Item> getItemsBySeller(int sellerId) {
        return items.stream()
                   .filter(item -> item.getSeller().getUserId() == sellerId)
                   .collect(Collectors.toList());
    }

    public Item getItemById(int itemId) {
        return items.stream()
                   .filter(item -> item.getItemId() == itemId)
                   .findFirst()
                   .orElse(null);
    }

    // Bid Management
    public Bid placeBid(int itemId, int bidderId, double amount) {
        Item item = getItemById(itemId);
        User bidder = users.stream()
                          .filter(u -> u.getUserId() == bidderId)
                          .findFirst()
                          .orElse(null);

        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }
        if (bidder == null) {
            throw new IllegalArgumentException("Bidder not found");
        }
        if (!item.isActive()) {
            throw new IllegalArgumentException("Auction is not active");
        }
        if (amount <= item.getCurrentPrice()) {
            throw new IllegalArgumentException("Bid must be higher than current price");
        }
        if (bidder.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        Bid bid = new Bid(nextBidId++, bidder, item, amount);
        item.addBid(bid);
        bidder.placeBid(bid);
        bids.add(bid);

        return bid;
    }

    public List<Bid> getBidsForItem(int itemId) {
        return bids.stream()
                  .filter(bid -> bid.getItem().getItemId() == itemId)
                  .collect(Collectors.toList());
    }

    public List<Bid> getBidsByUser(int userId) {
        return bids.stream()
                  .filter(bid -> bid.getBidder().getUserId() == userId)
                  .collect(Collectors.toList());
    }

    // Auction Management
    public void startAuction(int itemId) {
        Item item = getItemById(itemId);
        if (item != null) {
            item.startAuction();
        }
    }

    public void endAuction(int itemId) {
        Item item = getItemById(itemId);
        if (item != null) {
            item.endAuction();
            processAuctionEnd(item);
        }
    }

    private void processAuctionEnd(Item item) {
        if (item.getStatus() == Item.ItemStatus.SOLD) {
            Bid winningBid = item.getHighestBid();
            if (winningBid != null) {
                // Transfer money from bidder to seller
                User bidder = winningBid.getBidder();
                User seller = item.getSeller();
                
                bidder.updateBalance(-winningBid.getAmount());
                seller.updateBalance(winningBid.getAmount());
                
                winningBid.markAsWon();
                
                // Mark other bids as lost
                item.getBids().stream()
                    .filter(bid -> bid != winningBid)
                    .forEach(Bid::markAsLost);
            }
        } else if (item.getStatus() == Item.ItemStatus.EXPIRED) {
            // Mark all bids as lost
            item.getBids().forEach(Bid::markAsLost);
        }
    }

    public void processExpiredAuctions() {
        items.stream()
             .filter(Item::isExpired)
             .forEach(item -> endAuction(item.getItemId()));
    }

    // Search and Filter
    public List<Item> searchItems(String keyword) {
        return items.stream()
                   .filter(item -> item.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                                 item.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                   .collect(Collectors.toList());
    }

    public List<Item> getItemsByPriceRange(double minPrice, double maxPrice) {
        return items.stream()
                   .filter(item -> item.getCurrentPrice() >= minPrice && item.getCurrentPrice() <= maxPrice)
                   .collect(Collectors.toList());
    }

    // Statistics
    public Map<String, Integer> getCategoryStatistics() {
        return items.stream()
                   .collect(Collectors.groupingBy(
                       Item::getCategory,
                       Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                   ));
    }

    public double getTotalAuctionValue() {
        return items.stream()
                   .mapToDouble(Item::getCurrentPrice)
                   .sum();
    }

    // Initialize sample data
    private void initializeSampleData() {
        // Create sample users
        User seller1 = registerUser("seller1", "pass123", "seller1@auction.com", "John Seller", User.UserType.SELLER);
        User seller2 = registerUser("seller2", "pass123", "seller2@auction.com", "Jane Seller", User.UserType.SELLER);
        User buyer1 = registerUser("buyer1", "pass123", "buyer1@auction.com", "Bob Buyer", User.UserType.BUYER);
        User buyer2 = registerUser("buyer2", "pass123", "buyer2@auction.com", "Alice Buyer", User.UserType.BUYER);
        User bothUser = registerUser("bothuser", "pass123", "both@auction.com", "Charlie Both", User.UserType.BOTH);

        // Set initial balances
        seller1.setBalance(1000.0);
        seller2.setBalance(1000.0);
        buyer1.setBalance(5000.0);
        buyer2.setBalance(3000.0);
        bothUser.setBalance(2000.0);

        // Create sample items
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);
        LocalDateTime nextWeek = now.plusDays(7);

        Item item1 = createItem("Vintage Watch", "Beautiful antique watch from 1950s", 100.0, 80.0, 
                               now, tomorrow, seller1, "Jewelry");
        Item item2 = createItem("Gaming Laptop", "High-end gaming laptop with RTX 3080", 800.0, 700.0, 
                               now, nextWeek, seller2, "Electronics");
        Item item3 = createItem("Oil Painting", "Original oil painting by local artist", 200.0, 150.0, 
                               now, tomorrow, bothUser, "Art");

        // Start auctions
        item1.startAuction();
        item2.startAuction();
        item3.startAuction();

        // Place some sample bids
        placeBid(item1.getItemId(), buyer1.getUserId(), 120.0);
        placeBid(item1.getItemId(), buyer2.getUserId(), 150.0);
        placeBid(item2.getItemId(), buyer1.getUserId(), 850.0);
        placeBid(item3.getItemId(), buyer2.getUserId(), 220.0);
    }

    // Getters for data access
    public List<User> getUsers() { return new ArrayList<>(users); }
    public List<Item> getItems() { return new ArrayList<>(items); }
    public List<Bid> getBids() { return new ArrayList<>(bids); }

    // Balance Management Methods
    public void addBalance(int userId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        updateUserBalance(userId, amount);
    }

    public void deductBalance(int userId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        User user = users.stream()
                        .filter(u -> u.getUserId() == userId)
                        .findFirst()
                        .orElse(null);
        
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        
        if (user.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        
        updateUserBalance(userId, -amount);
    }

    public void setBalance(int userId, double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        
        User user = users.stream()
                        .filter(u -> u.getUserId() == userId)
                        .findFirst()
                        .orElse(null);
        
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        
        user.setBalance(amount);
    }

    public double getUserBalance(int userId) {
        return users.stream()
                   .filter(u -> u.getUserId() == userId)
                   .findFirst()
                   .map(User::getBalance)
                   .orElse(0.0);
    }
}
