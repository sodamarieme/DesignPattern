#!/bin/bash
# Script pour compiler et lancer BadWallet
# Prerequisites: Maven 3.6+, Java 17+

cd "$(dirname "$0")"

echo ""
echo "========================================"
echo "BadWallet Build & Run Script"
echo "========================================"
echo ""

echo "[1] Nettoyage du project..."
mvn clean

if [ $? -ne 0 ]; then
    echo "[ERROR] Nettoyage failed!"
    exit 1
fi

echo "[2] Compilation..."
mvn install

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed!"
    exit 1
fi

echo ""
echo "========================================"
echo "Build Successful!"
echo "========================================"
echo ""
echo "Pour lancer les services:"
echo ""
echo "Terminal 1 - BadWallet API (Port 8080):"
echo "  cd badwallet-api"
echo "  mvn spring-boot:run"
echo ""
echo "Terminal 2 - Payment Service (Port 8081):"
echo "  cd payment-service"
echo "  mvn spring-boot:run"
echo ""
echo "========================================"
echo ""
