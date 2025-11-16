@echo off
echo Starting Agricultural Monitoring System...
echo.

REM Check if PostgreSQL JDBC Driver exists
if not exist ".\lib\postgresql-42.7.8.jar" (
    echo PostgreSQL JDBC Driver not found. Please download it from:
    echo https://jdbc.postgresql.org/download/
    echo and place it in the lib folder.
    echo.
    pause
    exit /b 1
)

REM Compile the application
echo Compiling Java files...
javac -cp ".;.\lib\postgresql-42.7.8.jar" .\src\*.java
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

REM Run the application
echo Starting application...
java -cp ".;.\src;.\lib\postgresql-42.7.8.jar" MainFrame

pause