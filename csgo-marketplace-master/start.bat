@echo off
echo ========================================
echo    CS:GO Marketplace - Запуск сервера
echo ========================================
echo.

REM Проверка Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ОШИБКА] Java не установлена!
    echo Скачайте JDK: https://adoptium.net/
    pause
    exit /b
)
echo [OK] Java найдена

REM Проверка драйвера PostgreSQL
if not exist "backend\lib\postgresql-42.7.1.jar" (
    echo [ОШИБКА] Драйвер PostgreSQL не найден!
    echo Скачайте файл: https://jdbc.postgresql.org/download/postgresql-42.7.1.jar
    echo И положите в папку backend\lib\
    pause
    exit /b
)
echo [OK] Драйвер PostgreSQL найден

REM Запуск сервера
echo.
echo [ЗАПУСК] Сервер запускается...
echo Откройте браузер: http://localhost:8080
echo Для остановки нажмите Ctrl+C
echo.

java -cp "backend\src;backend\lib\postgresql-42.7.1.jar" com.csgomarket.model.Main

pause