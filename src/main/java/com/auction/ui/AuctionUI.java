package com.auction.ui;

import com.auction.model.*;
import com.auction.service.AuctionService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class AuctionUI {
    private AuctionService auctionService;
    private Scanner scanner;
    private User currentUser;
    private boolean isRunning;

    public AuctionUI() {
        this.auctionService = new AuctionService();
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void start() {
        System.out.println("=== Welcome to Online E-Auction System ===");
        
        while (isRunning) {
            if (currentUser == null) {
                showMainMenu();
            } else {
                showUserMenu();
            }
        }
        
        scanner.close();
    }

    private void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. View Active Auctions");
        System.out.println("4. Search Items");
        System.out.println("5. Admin Login");
        System.out.println("6. Exit");
        System.out.print("Enter your choice: ");

        int choice = getIntInput();
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                viewActiveAuctions();
                break;
            case 4:
                searchItems();
                break;
            case 5:
                adminLogin();
                break;
            case 6:
                isRunning = false;
                System.out.println("Thank you for using E-Auction System!");
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    private void showUserMenu() {
        System.out.println("\n=== User Menu - Welcome " + currentUser.getUsername() + " ===");
        System.out.println("1. View Profile");
        System.out.println("2. Browse Items");
        System.out.println("3. Place Bid");
        System.out.println("4. View My Bids");
        System.out.println("5. View My Items");
        System.out.println("6. Create New Item");
        System.out.println("7. Search Items");
        System.out.println("8. View Statistics");
        System.out.println("9. Manage Balance");
        System.out.println("10. Logout");
        System.out.print("Enter your choice: ");

        int choice = getIntInput();
        switch (choice) {
            case 1:
                viewProfile();
                break;
            case 2:
                browseItems();
                break;
            case 3:
                placeBid();
                break;
            case 4:
                viewMyBids();
                break;
            case 5:
                viewMyItems();
                break;
            case 6:
                if (canCreateItems()) {
                    createNewItem();
                } else {
                    System.out.println("Only sellers can create items.");
                }
                break;
            case 7:
                searchItems();
                break;
            case 8:
                viewStatistics();
                break;
            case 9:
                manageBalance();
                break;
            case 10:
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    private void login() {
        System.out.println("\n=== Login ===");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = auctionService.authenticateUser(username, password);
        if (user != null) {
            currentUser = user;
            System.out.println("Login successful! Welcome " + user.getFullName());
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    private void register() {
        System.out.println("\n=== User Registration ===");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine();
        
        System.out.println("Select user type:");
        System.out.println("1. Buyer");
        System.out.println("2. Seller");
        System.out.println("3. Both");
        System.out.print("Enter choice: ");
        
        int typeChoice = getIntInput();
        User.UserType userType;
        switch (typeChoice) {
            case 1:
                userType = User.UserType.BUYER;
                break;
            case 2:
                userType = User.UserType.SELLER;
                break;
            case 3:
                userType = User.UserType.BOTH;
                break;
            default:
                userType = User.UserType.BUYER;
        }

        try {
            User user = auctionService.registerUser(username, password, email, fullName, userType);
            System.out.println("Registration successful! User ID: " + user.getUserId());
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private void viewProfile() {
        System.out.println("\n=== User Profile ===");
        System.out.println("User ID: " + currentUser.getUserId());
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Full Name: " + currentUser.getFullName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("User Type: " + currentUser.getUserType());
        System.out.println("Balance: $" + String.format("%.2f", currentUser.getBalance()));
    }

    private void browseItems() {
        System.out.println("\n=== Browse Items ===");
        List<Item> items = auctionService.getActiveItems();
        
        if (items.isEmpty()) {
            System.out.println("No active items found.");
            return;
        }

        displayItems(items);
    }

    private void placeBid() {
        System.out.println("\n=== Place Bid ===");
        List<Item> activeItems = auctionService.getActiveItems();
        
        if (activeItems.isEmpty()) {
            System.out.println("No active items to bid on.");
            return;
        }

        displayItems(activeItems);
        System.out.print("Enter item ID to bid on: ");
        int itemId = getIntInput();
        
        Item item = auctionService.getItemById(itemId);
        if (item == null || !item.isActive()) {
            System.out.println("Invalid item or item is not active.");
            return;
        }

        System.out.println("Current price: $" + String.format("%.2f", item.getCurrentPrice()));
        System.out.print("Enter your bid amount: $");
        double bidAmount = getDoubleInput();

        try {
            Bid bid = auctionService.placeBid(itemId, currentUser.getUserId(), bidAmount);
            System.out.println("Bid placed successfully! Bid ID: " + bid.getBidId());
        } catch (IllegalArgumentException e) {
            System.out.println("Bid failed: " + e.getMessage());
        }
    }

    private void viewMyBids() {
        System.out.println("\n=== My Bids ===");
        List<Bid> myBids = auctionService.getBidsByUser(currentUser.getUserId());
        
        if (myBids.isEmpty()) {
            System.out.println("You haven't placed any bids yet.");
            return;
        }

        for (Bid bid : myBids) {
            System.out.println("Bid ID: " + bid.getBidId());
            System.out.println("Item: " + bid.getItem().getTitle());
            System.out.println("Amount: $" + String.format("%.2f", bid.getAmount()));
            System.out.println("Status: " + bid.getStatus());
            System.out.println("Time: " + bid.getBidTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("---");
        }
    }

    private void viewMyItems() {
        if (!canCreateItems()) {
            System.out.println("Only sellers can view their items.");
            return;
        }

        System.out.println("\n=== My Items ===");
        List<Item> myItems = auctionService.getItemsBySeller(currentUser.getUserId());
        
        if (myItems.isEmpty()) {
            System.out.println("You haven't listed any items yet.");
            return;
        }

        displayItems(myItems);
    }

    private void createNewItem() {
        System.out.println("\n=== Create New Item ===");
        
        System.out.print("Enter item title: ");
        String title = scanner.nextLine();
        System.out.print("Enter item description: ");
        String description = scanner.nextLine();
        System.out.print("Enter starting price: $");
        double startingPrice = getDoubleInput();
        System.out.print("Enter reserve price: $");
        double reservePrice = getDoubleInput();
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        
        System.out.print("Enter duration in days: ");
        int durationDays = getIntInput();
        
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusDays(durationDays);

        try {
            Item item = auctionService.createItem(title, description, startingPrice, reservePrice, 
                                               startTime, endTime, currentUser, category);
            System.out.println("Item created successfully! Item ID: " + item.getItemId());
            
            System.out.print("Do you want to start the auction now? (y/n): ");
            String choice = scanner.nextLine().toLowerCase();
            if (choice.equals("y") || choice.equals("yes")) {
                auctionService.startAuction(item.getItemId());
                System.out.println("Auction started!");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Failed to create item: " + e.getMessage());
        }
    }

    private void searchItems() {
        System.out.println("\n=== Search Items ===");
        System.out.println("1. Search by keyword");
        System.out.println("2. Search by category");
        System.out.println("3. Search by price range");
        System.out.print("Enter choice: ");
        
        int choice = getIntInput();
        List<Item> results = null;
        
        switch (choice) {
            case 1:
                System.out.print("Enter search keyword: ");
                String keyword = scanner.nextLine();
                results = auctionService.searchItems(keyword);
                break;
            case 2:
                System.out.print("Enter category: ");
                String category = scanner.nextLine();
                results = auctionService.getItemsByCategory(category);
                break;
            case 3:
                System.out.print("Enter minimum price: $");
                double minPrice = getDoubleInput();
                System.out.print("Enter maximum price: $");
                double maxPrice = getDoubleInput();
                results = auctionService.getItemsByPriceRange(minPrice, maxPrice);
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }

        if (results == null || results.isEmpty()) {
            System.out.println("No items found.");
        } else {
            System.out.println("Search results:");
            displayItems(results);
        }
    }

    private void viewActiveAuctions() {
        System.out.println("\n=== Active Auctions ===");
        List<Item> activeItems = auctionService.getActiveItems();
        
        if (activeItems.isEmpty()) {
            System.out.println("No active auctions found.");
            return;
        }

        displayItems(activeItems);
    }

    private void viewStatistics() {
        System.out.println("\n=== Auction Statistics ===");
        
        Map<String, Integer> categoryStats = auctionService.getCategoryStatistics();
        System.out.println("Items by Category:");
        for (Map.Entry<String, Integer> entry : categoryStats.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " items");
        }
        
        System.out.println("Total auction value: $" + String.format("%.2f", auctionService.getTotalAuctionValue()));
        System.out.println("Total active items: " + auctionService.getActiveItems().size());
        System.out.println("Total users: " + auctionService.getUsers().size());
    }

    private void manageBalance() {
        System.out.println("\n=== Balance Management ===");
        System.out.println("Current Balance: $" + String.format("%.2f", currentUser.getBalance()));
        System.out.println("1. Add Money to Balance");
        System.out.println("2. Set Balance to Specific Amount");
        System.out.println("3. Back to Main Menu");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        switch (choice) {
            case 1:
                addMoneyToBalance();
                break;
            case 2:
                setBalanceToAmount();
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void addMoneyToBalance() {
        System.out.print("Enter amount to add: $");
        double amount = getDoubleInput();
        
        try {
            auctionService.addBalance(currentUser.getUserId(), amount);
            System.out.println("Successfully added $" + String.format("%.2f", amount) + " to your balance.");
            System.out.println("New Balance: $" + String.format("%.2f", currentUser.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void setBalanceToAmount() {
        System.out.print("Enter new balance amount: $");
        double amount = getDoubleInput();
        
        try {
            auctionService.setBalance(currentUser.getUserId(), amount);
            System.out.println("Balance successfully set to $" + String.format("%.2f", amount));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void adminLogin() {
        System.out.println("\n=== Admin Authentication ===");
        System.out.println("Admin access requires special credentials.");
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();
        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();
        
        // Check if user exists and has admin privileges
        User adminUser = auctionService.authenticateUser(username, password);
        
        if (adminUser == null) {
            System.out.println("Invalid admin credentials. Access denied.");
            return;
        }
        
        // Check if user has admin role (Seller or Both can be admin)
        if (adminUser.getUserType() == User.UserType.BUYER) {
            System.out.println("Access denied. Only sellers and administrators can access admin functions.");
            return;
        }
        
        System.out.println("Admin authentication successful! Welcome " + adminUser.getFullName());
        showAdminMenu(adminUser);
    }

    private void showAdminMenu(User adminUser) {
        boolean adminRunning = true;
        
        while (adminRunning) {
            System.out.println("\n=== Admin Menu - " + adminUser.getUsername() + " ===");
            System.out.println("1. View All Users");
            System.out.println("2. Manage User Balance");
            System.out.println("3. View System Statistics");
            System.out.println("4. View All Items");
            System.out.println("5. View All Bids");
            System.out.println("6. Logout from Admin");
            System.out.print("Enter your choice: ");
            
            int choice = getIntInput();
            switch (choice) {
                case 1:
                    viewAllUsers();
                    break;
                case 2:
                    manageUserBalance();
                    break;
                case 3:
                    viewSystemStatistics();
                    break;
                case 4:
                    viewAllItems();
                    break;
                case 5:
                    viewAllBids();
                    break;
                case 6:
                    adminRunning = false;
                    System.out.println("Logged out from admin panel.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void viewSystemStatistics() {
        System.out.println("\n=== System Statistics ===");
        
        List<User> users = auctionService.getUsers();
        List<Item> items = auctionService.getItems();
        List<Bid> bids = auctionService.getBids();
        
        System.out.println("=== User Statistics ===");
        System.out.println("Total Users: " + users.size());
        
        long buyerCount = users.stream().filter(u -> u.getUserType() == User.UserType.BUYER).count();
        long sellerCount = users.stream().filter(u -> u.getUserType() == User.UserType.SELLER).count();
        long bothCount = users.stream().filter(u -> u.getUserType() == User.UserType.BOTH).count();
        
        System.out.println("Buyers: " + buyerCount);
        System.out.println("Sellers: " + sellerCount);
        System.out.println("Both: " + bothCount);
        
        double totalUserBalance = users.stream().mapToDouble(User::getBalance).sum();
        System.out.println("Total System Balance: $" + String.format("%.2f", totalUserBalance));
        
        System.out.println("\n=== Item Statistics ===");
        System.out.println("Total Items: " + items.size());
        
        long activeItems = items.stream().filter(Item::isActive).count();
        long soldItems = items.stream().filter(i -> i.getStatus() == Item.ItemStatus.SOLD).count();
        long expiredItems = items.stream().filter(i -> i.getStatus() == Item.ItemStatus.EXPIRED).count();
        
        System.out.println("Active Items: " + activeItems);
        System.out.println("Sold Items: " + soldItems);
        System.out.println("Expired Items: " + expiredItems);
        
        System.out.println("\n=== Bid Statistics ===");
        System.out.println("Total Bids: " + bids.size());
        
        long activeBids = bids.stream().filter(b -> b.getStatus() == Bid.BidStatus.ACTIVE).count();
        long wonBids = bids.stream().filter(b -> b.getStatus() == Bid.BidStatus.WON).count();
        long lostBids = bids.stream().filter(b -> b.getStatus() == Bid.BidStatus.LOST).count();
        
        System.out.println("Active Bids: " + activeBids);
        System.out.println("Won Bids: " + wonBids);
        System.out.println("Lost Bids: " + lostBids);
    }

    private void viewAllItems() {
        System.out.println("\n=== All Items ===");
        List<Item> items = auctionService.getItems();
        
        if (items.isEmpty()) {
            System.out.println("No items found.");
            return;
        }

        for (Item item : items) {
            System.out.println("Item ID: " + item.getItemId());
            System.out.println("Title: " + item.getTitle());
            System.out.println("Description: " + item.getDescription());
            System.out.println("Starting Price: $" + String.format("%.2f", item.getStartingPrice()));
            System.out.println("Current Price: $" + String.format("%.2f", item.getCurrentPrice()));
            System.out.println("Reserve Price: $" + String.format("%.2f", item.getReservePrice()));
            System.out.println("Category: " + item.getCategory());
            System.out.println("Status: " + item.getStatus());
            System.out.println("Seller: " + item.getSeller().getUsername());
            System.out.println("Start Time: " + item.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("End Time: " + item.getEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("Total Bids: " + item.getBids().size());
            System.out.println("---");
        }
    }

    private void viewAllBids() {
        System.out.println("\n=== All Bids ===");
        List<Bid> bids = auctionService.getBids();
        
        if (bids.isEmpty()) {
            System.out.println("No bids found.");
            return;
        }

        for (Bid bid : bids) {
            System.out.println("Bid ID: " + bid.getBidId());
            System.out.println("Bidder: " + bid.getBidder().getUsername());
            System.out.println("Item: " + bid.getItem().getTitle());
            System.out.println("Amount: $" + String.format("%.2f", bid.getAmount()));
            System.out.println("Status: " + bid.getStatus());
            System.out.println("Time: " + bid.getBidTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("---");
        }
    }

    private void viewAllUsers() {
        System.out.println("\n=== All Users ===");
        List<User> users = auctionService.getUsers();
        
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for (User user : users) {
            System.out.println("User ID: " + user.getUserId());
            System.out.println("Username: " + user.getUsername());
            System.out.println("Full Name: " + user.getFullName());
            System.out.println("Email: " + user.getEmail());
            System.out.println("User Type: " + user.getUserType());
            System.out.println("Balance: $" + String.format("%.2f", user.getBalance()));
            System.out.println("---");
        }
    }

    private void manageUserBalance() {
        System.out.println("\n=== Manage User Balance ===");
        System.out.print("Enter User ID to manage: ");
        int userId = getIntInput();
        
        User targetUser = auctionService.getUsers().stream()
                                      .filter(u -> u.getUserId() == userId)
                                      .findFirst()
                                      .orElse(null);
        
        if (targetUser == null) {
            System.out.println("User not found.");
            return;
        }
        
        System.out.println("Managing balance for: " + targetUser.getUsername());
        System.out.println("Current Balance: $" + String.format("%.2f", targetUser.getBalance()));
        System.out.println("1. Add Money");
        System.out.println("2. Deduct Money");
        System.out.println("3. Set Balance");
        System.out.print("Enter choice: ");
        
        int choice = getIntInput();
        System.out.print("Enter amount: $");
        double amount = getDoubleInput();
        
        try {
            switch (choice) {
                case 1:
                    auctionService.addBalance(userId, amount);
                    System.out.println("Successfully added $" + String.format("%.2f", amount) + " to " + targetUser.getUsername());
                    break;
                case 2:
                    auctionService.deductBalance(userId, amount);
                    System.out.println("Successfully deducted $" + String.format("%.2f", amount) + " from " + targetUser.getUsername());
                    break;
                case 3:
                    auctionService.setBalance(userId, amount);
                    System.out.println("Successfully set balance to $" + String.format("%.2f", amount) + " for " + targetUser.getUsername());
                    break;
                default:
                    System.out.println("Invalid choice.");
                    return;
            }
            
            // Refresh user data
            targetUser = auctionService.getUsers().stream()
                                     .filter(u -> u.getUserId() == userId)
                                     .findFirst()
                                     .orElse(null);
            
            if (targetUser != null) {
                System.out.println("New Balance: $" + String.format("%.2f", targetUser.getBalance()));
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void logout() {
        currentUser = null;
        System.out.println("Logged out successfully.");
    }

    private boolean canCreateItems() {
        return currentUser.getUserType() == User.UserType.SELLER || 
               currentUser.getUserType() == User.UserType.BOTH;
    }

    private void displayItems(List<Item> items) {
        for (Item item : items) {
            System.out.println("Item ID: " + item.getItemId());
            System.out.println("Title: " + item.getTitle());
            System.out.println("Description: " + item.getDescription());
            System.out.println("Current Price: $" + String.format("%.2f", item.getCurrentPrice()));
            System.out.println("Starting Price: $" + String.format("%.2f", item.getStartingPrice()));
            System.out.println("Category: " + item.getCategory());
            System.out.println("Status: " + item.getStatus());
            System.out.println("Seller: " + item.getSeller().getUsername());
            System.out.println("End Time: " + item.getEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("---");
        }
    }

    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private double getDoubleInput() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
