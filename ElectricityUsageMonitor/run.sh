#!/bin/bash

echo "Smart Electricity Usage Monitor"
echo "============================="
echo

echo "Checking if Maven is installed..."
if ! command -v mvn &> /dev/null; then
    echo "Maven not found. Please install Maven first."
    exit 1
fi

echo
echo "Compiling the project..."
mvn clean compile
if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo
echo "Running the application..."
mvn exec:java -Dexec.mainClass="Main"
