@echo off
setlocal
cd /d "%~dp0"
set "PORT=8081"
for /f "delims=" %%i in ('powershell -NoProfile -Command "$b=New-Object byte[] 32; $r=[Security.Cryptography.RandomNumberGenerator]::Create(); $r.GetBytes($b); [Convert]::ToBase64String($b)"') do set "JWT_SECRET=%%i"
if not defined JWT_SECRET (echo No se genero JWT_SECRET & pause & exit /b 1)
echo Abra http://localhost:8081 en el navegador cuando el servidor inicie.
java -jar compilados\motocore-api-1.0.0.jar
pause
