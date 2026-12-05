@echo off
setlocal
cd /d "%~dp0motocore-api"
set "PORT=8081"
set "PATH=%USERPROFILE%\apache-maven-3.9.11\bin;%PATH%"
where java >nul 2>&1 || (echo Java no disponible. & pause & exit /b 1)
where mvn >nul 2>&1 || (echo Maven no disponible. & pause & exit /b 1)
for /f "delims=" %%i in ('powershell -NoProfile -Command "$b=New-Object byte[] 32; $r=[Security.Cryptography.RandomNumberGenerator]::Create(); $r.GetBytes($b); [Convert]::ToBase64String($b)"') do set "JWT_SECRET=%%i"
if not defined JWT_SECRET (echo No fue posible generar clave JWT. & pause & exit /b 1)
call mvn -B -DskipTests package
if errorlevel 1 (echo Error de compilacion. & pause & exit /b 1)
echo Iniciando MotoCore en http://localhost:8081
java -jar target\motocore-api-1.0.0.jar
pause
