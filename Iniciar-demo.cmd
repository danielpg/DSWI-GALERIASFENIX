@echo off
setlocal
cd /d "%~dp0"
where java.exe >nul 2>nul || (echo Se requiere Java 21. & pause & exit /b 1)
where npm.cmd >nul 2>nul || (echo Se requiere Node.js 24 o una version compatible con Angular 21. & pause & exit /b 1)
pushd frontend
if not exist "node_modules\.bin\ng.cmd" (
  call npm.cmd ci
  if errorlevel 1 (
    popd
    pause
    exit /b 1
  )
)
popd
start "Galerias Fenix - API demo" /D "%~dp0." cmd.exe /k "set PORT=7000&& set SERVER_ADDRESS=127.0.0.1&& mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo"
start "Galerias Fenix - Angular" /D "%~dp0frontend" cmd.exe /k "npm.cmd start -- --open"
echo API demo: http://127.0.0.1:7000
echo Angular:  http://127.0.0.1:4200
echo Espera a que la API indique que arranco antes de ingresar.
