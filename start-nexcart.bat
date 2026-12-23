@echo off
setlocal EnableExtensions
title NexCart Launcher
pushd "%~dp0"

echo ========================================================
echo          NexCart - One-Click Local Launcher
echo ========================================================
echo.

REM --- 1. Check MySQL (port 3306) ---
echo [1/4] Checking MySQL (port 3306)...
call :CheckPort 3306
if not errorlevel 1 goto MYSQL_OK

echo       MySQL is not running. Attempting to start MySQL80 service...
net start MySQL80 >nul 2>&1
timeout /t 3 /nobreak >nul
call :CheckPort 3306
if not errorlevel 1 goto MYSQL_OK

echo       [ERROR] Could not start MySQL automatically. Please start MySQL service manually and retry.
pause
exit /b 1

:MYSQL_OK
echo       [OK] MySQL is running on port 3306.
echo.

REM --- 2. Check Redis (port 6379) / Docker ---
echo [2/4] Checking Redis (port 6379)...
call :CheckPort 6379
if not errorlevel 1 goto REDIS_OK

docker info >nul 2>&1
if not errorlevel 1 goto START_REDIS

echo       Docker Desktop is not running. Starting Docker Desktop...
if exist "%LOCALAPPDATA%\Programs\DockerDesktop\Docker Desktop.exe" (
    start "" "%LOCALAPPDATA%\Programs\DockerDesktop\Docker Desktop.exe"
) else if exist "C:\Program Files\Docker\Docker\Docker Desktop.exe" (
    start "" "C:\Program Files\Docker\Docker\Docker Desktop.exe"
) else (
    echo       [ERROR] Docker Desktop not found. Please start Docker Desktop or Redis manually.
    pause
    exit /b 1
)

echo       Waiting for Docker engine to be ready...
set /a TRIES=0

:WAIT_DOCKER
set /a TRIES+=1
docker info >nul 2>&1
if not errorlevel 1 goto START_REDIS
if %TRIES% GEQ 35 (
    echo       [ERROR] Docker took too long to start. Open Docker Desktop, wait until ready, then retry.
    pause
    exit /b 1
)
timeout /t 2 /nobreak >nul
goto WAIT_DOCKER

:START_REDIS
echo       Starting Redis container (nexcart-redis)...
docker compose up -d redis
if errorlevel 1 (
    echo       [ERROR] Failed to start Redis container.
    pause
    exit /b 1
)
timeout /t 2 /nobreak >nul

:REDIS_OK
echo       [OK] Redis is running on port 6379.
echo.

REM --- 3. Check Ollama (port 11434) ---
echo [3/4] Checking Ollama AI server (port 11434)...
call :CheckPort 11434
if not errorlevel 1 goto OLLAMA_RUNNING

where ollama >nul 2>&1
if errorlevel 1 goto OLLAMA_MISSING

echo       Starting Ollama server in a minimized window...
start "NexCart Ollama Server" /min cmd /c "ollama serve"
timeout /t 3 /nobreak >nul
echo       [OK] Ollama started on port 11434.
goto OLLAMA_DONE

:OLLAMA_RUNNING
echo       [OK] Ollama is already running on port 11434.
goto OLLAMA_DONE

:OLLAMA_MISSING
echo       [NOTE] Ollama not found in PATH. App will run, AI recommendations will be unavailable.

:OLLAMA_DONE
echo.

REM --- 4. Start NexCart Spring Boot App (port 8081) ---
echo [4/4] Checking NexCart Spring Boot app (port 8081)...
call :CheckPort 8081
if not errorlevel 1 goto APP_ALREADY_RUNNING

echo       Launching NexCart Spring Boot server in a new window...
start "NexCart Backend (Port 8081)" cmd /k "cd /d ""%~dp0"" && mvnw.cmd spring-boot:run"

echo       Waiting for http://localhost:8081/actuator/health to report UP...
set /a APP_TRIES=0

:WAIT_APP
set /a APP_TRIES+=1
powershell -NoProfile -Command "try { $r = Invoke-RestMethod -Uri 'http://localhost:8081/actuator/health' -TimeoutSec 2; if ($r.status -eq 'UP') { exit 0 } else { exit 1 } } catch { exit 1 }"
if not errorlevel 1 goto APP_OK
if %APP_TRIES% GEQ 45 (
    echo       [NOTE] App is taking longer than expected. Check the 'NexCart Backend (Port 8081)' window for logs.
    pause
    exit /b 1
)
timeout /t 2 /nobreak >nul
goto WAIT_APP

:APP_ALREADY_RUNNING
echo       [OK] NexCart is already running on http://localhost:8081.

:APP_OK
echo.
echo ========================================================
echo   NexCart is UP and RUNNING!
echo.
echo   Store URL   : http://localhost:8081
echo   Swagger UI  : http://localhost:8081/swagger-ui/index.html
echo   Health Check: http://localhost:8081/actuator/health
echo.
echo   Demo User   : user@nexcart.com  / user123
echo   Demo Admin  : admin@nexcart.com / admin123
echo ========================================================
echo.
start "" "http://localhost:8081"
echo Tip: Double-click stop-nexcart.bat whenever you want to stop NexCart.
pause
popd
exit /b 0

:CheckPort
powershell -NoProfile -Command "try { $c = New-Object System.Net.Sockets.TcpClient('127.0.0.1', %1); $c.Close(); exit 0 } catch { exit 1 }"
exit /b %errorlevel%
