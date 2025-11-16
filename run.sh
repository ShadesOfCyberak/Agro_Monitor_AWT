#!/bin/bash

echo "Starting Agricultural Monitoring System..."
echo

# Check if PostgreSQL JDBC Driver exists
if [ ! -f "./lib/postgresql-42.7.8.jar" ]; then
    echo "PostgreSQL JDBC Driver not found. Please download it from:"
    echo "https://jdbc.postgresql.org/download/"
    echo "and place it in the lib folder."
    echo
    read -p "Press Enter to continue..."
    exit 1
fi

# Compile the application
echo "Compiling Java files..."
javac -cp ".:./lib/postgresql-42.7.8.jar" ./src/*.java
if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    read -p "Press Enter to continue..."
    exit 1
fi

# Run the application
echo "Starting application..."
java -cp ".:./src:./lib/postgresql-42.7.8.jar" MainFrame

read -p "Press Enter to continue..."