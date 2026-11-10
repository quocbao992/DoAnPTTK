@echo off
setlocal
echo ======================================================================
echo   WEBGYM FITNESS - KHOI DONG TOAN BO MOI TRUONG PHAT TRIEN (DEV)
echo ======================================================================
echo.

cd /d "%~dp0"

echo [1/3] Khoi dong Docker Services: SQL Server, Redis, Auto Seed Data...
docker compose up -d

echo.
echo [2/3] Khoi dong Frontend tai http://localhost:3636 ...
start "WebGym Frontend - Port 3636" cmd /k "cd frontend && npm run dev"

echo.
echo [3/3] Khoi dong Backend Spring Boot tai http://localhost:8080 ...
echo ======================================================================
echo.

call mvnw.cmd spring-boot:run
pause
