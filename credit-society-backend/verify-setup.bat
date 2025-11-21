@echo off
echo Starting Credit Society Backend Verification...
echo.

echo 1. Building the application...
call gradlew clean build
if %ERRORLEVEL% neq 0 (
    echo Build failed!
    pause
    exit /b 1
)

echo.
echo 2. Running tests...
call gradlew test
if %ERRORLEVEL% neq 0 (
    echo Tests failed!
    pause
    exit /b 1
)

echo.
echo 3. All checks passed! The application is ready.
echo.
echo To start the application:
echo   gradlew bootRun
echo.
echo The application will be available at:
echo   - API: http://localhost:8081/api
echo   - Swagger UI: http://localhost:8081/api/swagger-ui.html
echo.
echo Default credentials:
echo   Username: philo
echo   Password: 1234
echo.
pause