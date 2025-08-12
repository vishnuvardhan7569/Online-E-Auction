package com.auction.model;

import java.time.LocalDateTime;

public class Bid {
    private int bidId;
    private User bidder;
    private Item item;
    private double amount;
    private LocalDateTime bidTime;
    private BidStatus status;

    public enum BidStatus {
        ACTIVE, WON, LOST, CANCELLED
    }

    public Bid(int bidId, User bidder, Item item, double amount) {
        this.bidId = bidId;
        this.bidder = bidder;
        this.item = item;
        this.amount = amount;
        this.bidTime = LocalDateTime.now();
        this.status = BidStatus.ACTIVE;
    }

    // Getters and Setters
    public int getBidId() { return bidId; }
    public void setBidId(int bidId) { this.bidId = bidId; }
    
    public User getBidder() { return bidder; }
    public void setBidder(User bidder) { this.bidder = bidder; }
    
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public LocalDateTime getBidTime() { return bidTime; }
    public void setBidTime(LocalDateTime bidTime) { this.bidTime = bidTime; }
    
    public BidStatus getStatus() { return status; }
    public void setStatus(BidStatus status) { this.status = status; }

    // Business methods
    public boolean isValid() {
        return status == BidStatus.ACTIVE && 
               item.isActive() && 
               amount > item.getCurrentPrice();
    }

    public void markAsWon() {
        this.status = BidStatus.WON;
    }

    public void markAsLost() {
        this.status = BidStatus.LOST;
    }

    public void cancel() {
        this.status = BidStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return "Bid{" +
                "bidId=" + bidId +
                ", bidder=" + bidder.getUsername() +
                ", item=" + item.getTitle() +
                ", amount=" + amount +
                ", bidTime=" + bidTime +
                ", status=" + status +
                '}';
    }
}
