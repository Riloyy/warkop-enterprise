#!/bin/bash
# Startup script untuk Warkop Nusantara

echo "========================================"
echo "  Warkop Nusantara - Startup Script"
echo "========================================"
echo ""

PROJECT_DIR="D:\Documents\learn\JAVA_ENT\UTS\warkop-friend"

echo "[1/3] Cleaning Backend..."
cd "$PROJECT_DIR"
mvn clean 2>&1 | tail -5

echo ""
echo "[2/3] Starting Backend (Port 8090)..."
echo "URL: http://localhost:8090"
gnome-terminal -- bash -c "cd '$PROJECT_DIR' && mvn spring-boot:run; exec bash" &
BACKEND_PID=$!

echo "Waiting 20 seconds for Backend to start..."
sleep 20

echo ""
echo "[3/4] Cleaning & Starting Frontend (Port 8080)..."
echo "URL: http://localhost:8080"
cd "$PROJECT_DIR/warkop-frontend"
mvn clean 2>&1 | tail -5

echo ""
echo "Starting Frontend..."
gnome-terminal -- bash -c "cd '$PROJECT_DIR/warkop-frontend' && mvn spring-boot:run; exec bash" &
FRONTEND_PID=$!

echo ""
echo "========================================"
echo "✅ Applications Started!"
echo "========================================"
echo ""
echo "Backend:  http://localhost:8090"
echo "Frontend: http://localhost:8080"
echo ""
echo "Opening browser..."
sleep 5

# Open browser
if command -v xdg-open > /dev/null; then
    xdg-open http://localhost:8080
elif command -v open > /dev/null; then
    open http://localhost:8080
fi

echo ""
echo "Press Ctrl+C to stop all services"
wait
