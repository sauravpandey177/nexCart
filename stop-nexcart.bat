@echo off
setlocal EnableExtensions
title Stop NexCart
pushd "%~dp0"

echo ========================================================
echo             Stopping NexCart Services
echo ========================================================
echo.

echo [1/3] Stopping NexCart Backend on port 8081...
powershell -NoProfile -Command "$conns = Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue; if ($conns) { $conns | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }; Write-Host '      [OK] Stopped backend on port 8081.' } else { Write-Host '      [OK] Backend was not running.' }"

echo [2/3] Stopping Redis container (nexcart-redis)...
docker compose stop redis >nul 2>&1
if not errorlevel 1 (
    echo       [OK] Stopped nexcart-redis.
) else (
    echo       [NOTE] Docker not running or Redis already stopped.
)

echo [3/3] Stopping Ollama window launched by NexCart...
taskkill /FI "WINDOWTITLE eq NexCart Ollama Server*" /T /F >nul 2>&1
echo       [OK] Done.

echo.
echo All NexCart services stopped cleanly! (MySQL80 service left running.)
pause
popd
endlocal
