@echo off
REM Life Saver BD - Environment Variable Verification
echo.
echo ================================================
echo    Life Saver BD - Environment Check
echo ================================================
echo.

REM Check if OPENAI_API_KEY is set
if defined OPENAI_API_KEY (
    echo [OK] OPENAI_API_KEY is set
    echo      Value: %OPENAI_API_KEY:~0,20%...
    echo.
) else (
    echo [ERROR] OPENAI_API_KEY is NOT set
    echo.
    echo To set it, run:
    echo setx OPENAI_API_KEY "your-api-key-here"
    echo.
)

echo ================================================
echo.

REM Check if .env file exists
if exist .env (
    echo [OK] .env file exists
) else (
    echo [WARNING] .env file not found
)

echo.
echo Next Steps:
echo 1. Close and reopen VS Code (File -^> Exit)
echo 2. Run: ./mvnw spring-boot:run
echo 3. Check for: "Using OpenAI API Key from environment variable"
echo.

pause
