package com.auction.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Item {
    private int itemId;
    private String title;
    private String description;
    private double startingPrice;
    private double currentPrice;
    private double reservePrice;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ItemStatus status;
    private User seller;
    private List<Bid> bids;
    private String category;

    public enum ItemStatus {
        PENDING, ACTIVE, SOLD, EXPIRED, CANCELLED
    }

    public Item(int itemId, String title, String description, double startingPrice, 
                double reservePrice, LocalDateTime startTime, LocalDateTime endTime, 
                User seller, String category) {
        this.itemId = itemId;
        this.title = title;
        this.description = description;
        this.startingPrice = startingPrice;
        this.currentPrice = startingPrice;
        this.reservePrice = reservePrice;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = ItemStatus.PENDING;
        this.seller = seller;
        this.bids = new ArrayList<>();
        this.category = category;
    }

    // Getters and Setters
    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public double getStartingPrice() { return startingPrice; }
    public void setStartingPrice(double startingPrice) { this.startingPrice = startingPrice; }
    
    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }
    
    public double getReservePrice() { return reservePrice; }
    public void setReservePrice(double reservePrice) { this.reservePrice = reservePrice; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    
    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }
    
    public User getSeller() { return seller; }
    public void setSeller(User seller) { this.seller = seller; }
    
    public List<Bid> getBids() { return bids; }
    public void setBids(List<Bid> bids) { this.bids = bids; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    // Business methods
    public void addBid(Bid bid) {
        if (status == ItemStatus.ACTIVE && bid.getAmount() > currentPrice) {
            bids.add(bid);
            currentPrice = bid.getAmount();
        }
    }

    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return status == ItemStatus.ACTIVE && 
               now.isAfter(startTime) && 
               now.isBefore(endTime);
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(endTime);
    }

    public Bid getHighestBid() {
        if (bids.isEmpty()) {
            return null;
        }
        return bids.stream()
                  .max((b1, b2) -> Double.compare(b1.getAmount(), b2.getAmount()))
                  .orElse(null);
    }

    public void startAuction() {
        if (status == ItemStatus.PENDING) {
            status = ItemStatus.ACTIVE;
        }
    }

    public void endAuction() {
        if (status == ItemStatus.ACTIVE) {
            if (isExpired()) {
                status = ItemStatus.EXPIRED;
            } else if (getHighestBid() != null && getHighestBid().getAmount() >= reservePrice) {
                status = ItemStatus.SOLD;
            }
        }
    }

    @Override
    public String toString() {
        return "Item{" +
                "itemId=" + itemId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", currentPrice=" + currentPrice +
                ", status=" + status +
                ", seller=" + seller.getUsername() +
                ", category='" + category + '\'' +
                '}';
    }
}
