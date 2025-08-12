@echo off
echo Starting Online E-Auction System...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 11 or higher and try again
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if errorlevel 1 (
    echo Warning: Maven is not installed or not in PATH
    echo Attempting to run with existing compiled classes...
    echo.
    
    REM Try to run directly if classes exist
    if exist "target\classes\com\auction\Main.class" (
        echo Running from compiled classes...
        java -cp target/classes com.auction.Main
    ) else (
        echo Error: No compiled classes found
        echo Please compile the project first or install Maven
        pause
        exit /b 1
    )
) else (
    echo Building and running with Maven...
    echo.
    mvn clean compile exec:java -Dexec.mainClass="com.auction.Main"
)

pause
