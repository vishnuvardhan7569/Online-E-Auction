package com.auction;

import com.auction.ui.AuctionUI;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting Online E-Auction System...");
        
        try {
            AuctionUI auctionUI = new AuctionUI();
            auctionUI.start();
        } catch (Exception e) {
            System.err.println("An error occurred while running the auction system: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
