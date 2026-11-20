@echo off
title RentHub Web Admin Server
echo ================================================================
echo         RENTHUB WEB ADMIN PORTAL - HE THONG QUAN TRI
echo ================================================================
echo.
echo [*] Dang khoi dong may chu Web Admin tai http://localhost:5173 ...
echo [*] LUU Y: Vui long KHONG DONG cua so nay trong khi su dung web!
echo.

if exist "D:\HUBT\Nhom_1\WEB" (
    cd /d "D:\HUBT\Nhom_1\WEB"
) else (
    cd /d "%~dp0web"
)

timeout /t 2 /nobreak >nul
start "" http://localhost:5173
call npm run dev -- --host

pause
