#!/bin/bash

echo "Starting Online E-Auction System..."
echo

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 11 or higher and try again"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Warning: Maven is not installed or not in PATH"
    echo "Attempting to run with existing compiled classes..."
    echo
    
    # Try to run directly if classes exist
    if [ -f "target/classes/com/auction/Main.class" ]; then
        echo "Running from compiled classes..."
        java -cp target/classes com.auction.Main
    else
        echo "Error: No compiled classes found"
        echo "Please compile the project first or install Maven"
        exit 1
    fi
else
    echo "Building and running with Maven..."
    echo
    mvn clean compile exec:java -Dexec.mainClass="com.auction.Main"
fi
