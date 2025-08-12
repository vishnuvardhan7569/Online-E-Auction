# Online E-Auction System

A comprehensive Java-based console application for managing online auctions. This system allows users to register as buyers or sellers, list items for auction, place bids, and manage auction processes with secure admin access control.

## Features

### User Management
- **User Registration**: Register as Buyer, Seller, or Both
- **User Authentication**: Secure login system
- **User Profiles**: View and manage user information
- **Balance Management**: Track and manage user account balances
- **Self-Service Balance**: Users can add money to their own accounts

### Auction Management
- **Item Listing**: Sellers can create and list items for auction
- **Auction Creation**: Set starting price, reserve price, and duration
- **Bid Placement**: Buyers can place bids on active auctions
- **Auction Status**: Track auction states (Pending, Active, Sold, Expired, Cancelled)

### Item Management
- **Item Categories**: Organize items by categories (Electronics, Jewelry, Art, etc.)
- **Item Search**: Search items by keyword, category, or price range
- **Item Details**: Comprehensive item information including descriptions and pricing

### Bidding System
- **Real-time Bidding**: Place bids on active auctions
- **Bid Validation**: Ensures bids meet minimum requirements and user has sufficient balance
- **Bid History**: Track all bids placed by users
- **Automatic Processing**: System automatically processes auction endings

### Admin System (Secure Access)
- **Admin Authentication**: Secure login required for admin functions
- **Role-Based Access**: Only Sellers and Both users can access admin functions
- **User Management**: View all users and manage their balances
- **System Statistics**: Comprehensive system overview and analytics
- **Item Oversight**: View all items and bidding history
- **Balance Administration**: Add, deduct, or set user balances

### System Features
- **Sample Data**: Pre-loaded with sample users, items, and bids
- **Statistics**: View auction statistics and category breakdowns
- **Console Interface**: User-friendly command-line interface
- **Data Persistence**: In-memory data storage with sample initialization

## Project Structure

```
src/main/java/com/auction/
├── Main.java                 # Main application entry point
├── model/                    # Data models
│   ├── User.java            # User entity with roles and balance
│   ├── Item.java            # Auction item with status and pricing
│   └── Bid.java             # Bid entity with validation
├── service/                  # Business logic layer
│   └── AuctionService.java  # Core auction business logic
└── ui/                      # User interface layer
    └── AuctionUI.java       # Console-based user interface
```

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher (for building)

## Installation and Setup

### Option 1: Using Maven (Recommended)

1. **Clone or download the project**
2. **Navigate to project directory**
   ```bash
   cd online-eauction
   ```

3. **Build the project**
   ```bash
   mvn clean compile
   ```

4. **Run the application**
   ```bash
   mvn exec:java -Dexec.mainClass="com.auction.Main"
   ```

### Option 2: Direct Java Execution

1. **Compile the Java files**
   ```bash
   javac -d target/classes src/main/java/com/auction/**/*.java
   ```

2. **Run the application**
   ```bash
   java -cp target/classes com.auction.Main
   ```

### Option 3: Create Executable JAR

1. **Package the application**
   ```bash
   mvn clean package
   ```

2. **Run the JAR file**
   ```bash
   java -jar target/online-eauction-1.0.0.jar
   ```

## Usage Guide

### Getting Started

1. **Launch the application** - The system will start with sample data
2. **Browse as Guest** - View active auctions without logging in
3. **Register an Account** - Choose your user type (Buyer/Seller/Both)
4. **Login** - Access your personalized features

### For Buyers

- **Browse Items**: View all active auction items
- **Search Items**: Find specific items by keyword, category, or price
- **Place Bids**: Bid on items you're interested in
- **Track Bids**: Monitor your bidding history and status
- **View Profile**: Check your account balance and information

### For Sellers

- **Create Items**: List new items for auction
- **Set Pricing**: Define starting price and reserve price
- **Manage Auctions**: Start and monitor your auctions
- **View Statistics**: Track your auction performance

### Sample Data

The system comes pre-loaded with:
- **Users**: 5 sample users (2 sellers, 2 buyers, 1 both)
- **Items**: 3 sample auction items (Vintage Watch, Gaming Laptop, Oil Painting)
- **Bids**: Sample bids to demonstrate the system

### Sample Credentials

| Username | Password | Role | Balance | Admin Access |
|----------|----------|------|---------|--------------|
| seller1  | pass123  | Seller | $1000.00 | ✅ **YES** |
| seller2  | pass123  | Seller | $1000.00 | ✅ **YES** |
| buyer1   | pass123  | Buyer | $5000.00 | ❌ **NO** |
| buyer2   | pass123  | Buyer | $3000.00 | ❌ **NO** |
| bothuser | pass123  | Both | $2000.00 | ✅ **YES** |

### Admin Access Instructions

To access admin functions:
1. **From Main Menu**, select **Option 5: "Admin Login"**
2. **Enter credentials** of a Seller or Both user (e.g., `seller1` / `pass123`)
3. **Access granted** if authentication successful
4. **Available functions**:
   - View All Users
   - Manage User Balance
   - View System Statistics
   - View All Items
   - View All Bids

## System Architecture

### Design Patterns
- **MVC Pattern**: Separation of concerns between models, services, and UI
- **Service Layer**: Business logic encapsulation
- **Data Transfer Objects**: Clean data models with validation

### Key Components
- **User Management**: Handles user registration, authentication, and roles
- **Auction Engine**: Manages auction lifecycle and bid processing
- **Item Catalog**: Organizes and searches auction items
- **Bidding System**: Validates and processes user bids

### Data Flow
1. **User Input** → UI Layer
2. **Validation** → Service Layer
3. **Business Logic** → Service Layer
4. **Data Updates** → Model Layer
5. **Response** → UI Layer

## Features in Detail

### Auction Lifecycle
1. **Item Creation**: Seller creates item with details and pricing
2. **Auction Start**: Auction becomes active at specified time
3. **Bidding Period**: Users place bids during active period
4. **Auction End**: System automatically processes results
5. **Settlement**: Winners are determined and balances updated

### Bid Validation Rules
- Bid must be higher than current price
- User must have sufficient balance
- Auction must be active
- User cannot bid on their own items

### User Role Permissions
- **Buyer**: Can place bids, view items, manage profile, manage own balance
- **Seller**: Can create items, manage auctions, view statistics, access admin functions
- **Both**: Full access to buyer and seller features, plus admin access

### Balance Management Features
- **User Self-Service**: Add money to own account or set specific balance
- **Admin Control**: Administrators can add, deduct, or set any user's balance
- **Balance Validation**: System ensures users have sufficient funds for bidding
- **Real-time Updates**: Balance changes are reflected immediately

### Security Features
- **Admin Authentication Required**: No unauthorized access to admin functions
- **Role-Based Access Control**: Only sellers can access admin panel
- **Session Management**: Separate admin session with logout functionality
- **Input Validation**: Comprehensive validation for all user inputs

## Extensibility

The system is designed for easy extension:
- **Database Integration**: Replace in-memory storage with database
- **Web Interface**: Add web-based UI layer
- **Real-time Updates**: Implement WebSocket for live bidding
- **Payment Integration**: Add payment gateway integration
- **Notification System**: Email/SMS notifications for auction events

## Troubleshooting

### Common Issues

1. **Compilation Errors**
   - Ensure Java 11+ is installed
   - Check Maven installation and version
   - Verify project structure

2. **Runtime Errors**
   - Check console for error messages
   - Verify input format (numbers vs text)
   - Ensure proper menu navigation

3. **Data Issues**
   - System resets to sample data on each restart
   - All data is stored in memory (not persistent)

## Contributing

This is a demonstration project. To contribute:
1. Fork the repository
2. Create feature branch
3. Implement improvements
4. Submit pull request

## License

This project is for educational and demonstration purposes.

## Support

For questions or issues:
1. Check the troubleshooting section
2. Review the code structure
3. Verify system requirements

---

**Note**: This is a console-based application demonstrating core auction system concepts. For production use, consider adding database persistence, security features, and web interface.
