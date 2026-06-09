@echo off
echo Dang tim process tren port 8080...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8080') do (
    echo Dang kill process ID: %%a
    taskkill /F /PID %%a
)
echo Hoan thanh!
pause
