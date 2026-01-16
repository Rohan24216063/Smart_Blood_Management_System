# Life Saver BD - Environment Variables Setup Script
# Run this script in PowerShell Admin Mode

Write-Host "╔════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║     Life Saver BD - Environment Setup Script              ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# Check if running as Administrator
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

if (-not $isAdmin) {
    Write-Host "⚠️  WARNING: Not running as Administrator" -ForegroundColor Yellow
    Write-Host "For permanent setup, please run PowerShell as Admin" -ForegroundColor Yellow
    Write-Host ""
}

# Prompt for OpenAI API Key
Write-Host "🔑 Enter your OpenAI API Key:" -ForegroundColor Green
Write-Host "(Press Enter to use existing key if already set)" -ForegroundColor Gray
$apiKey = Read-Host "API Key"

if ([string]::IsNullOrWhiteSpace($apiKey)) {
    # Check if already set
    $existingKey = [System.Environment]::GetEnvironmentVariable("OPENAI_API_KEY", "User")
    
    if ($existingKey) {
        Write-Host "✅ Using existing API Key: $($existingKey.Substring(0, 20))..." -ForegroundColor Green
        $apiKey = $existingKey
    } else {
        Write-Host "❌ No API Key provided and none exists. Exiting." -ForegroundColor Red
        exit 1
    }
} else {
    # Validate API Key format
    if ($apiKey -notmatch "^sk-") {
        Write-Host "⚠️  WARNING: API Key should start with 'sk-'" -ForegroundColor Yellow
        Write-Host "Continue anyway? (Y/N)" -ForegroundColor Yellow
        $confirm = Read-Host
        if ($confirm -ne "Y") {
            Write-Host "❌ Setup cancelled" -ForegroundColor Red
            exit 1
        }
    }
    
    Write-Host ""
    Write-Host "Setting up environment variable..." -ForegroundColor Cyan
    
    # Set User Environment Variable (permanent)
    [System.Environment]::SetEnvironmentVariable("OPENAI_API_KEY", $apiKey, "User")
    
    # Set for current session
    $env:OPENAI_API_KEY = $apiKey
    
    Write-Host "✅ Environment variable set successfully!" -ForegroundColor Green
}

Write-Host ""
Write-Host "════════════════════════════════════════════════════════════" -ForegroundColor Cyan

# Verify
Write-Host ""
Write-Host "🔍 Verifying setup..." -ForegroundColor Cyan
$verifyKey = [System.Environment]::GetEnvironmentVariable("OPENAI_API_KEY", "User")

if ($verifyKey) {
    Write-Host "✅ OPENAI_API_KEY is set" -ForegroundColor Green
    Write-Host "   Value: $($verifyKey.Substring(0, 20))..." -ForegroundColor Gray
} else {
    Write-Host "❌ Failed to set environment variable" -ForegroundColor Red
    Write-Host "   Try running as Administrator" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "════════════════════════════════════════════════════════════" -ForegroundColor Cyan

# Create .env file
Write-Host ""
Write-Host "📝 Creating .env file..." -ForegroundColor Cyan

$envContent = @"
# Life Saver BD - Environment Variables
# This file is generated automatically

OPENAI_API_KEY=$apiKey

# Add other environment variables below:
# DB_HOST=localhost
# DB_PORT=3306
# DB_NAME=lifesaverbd
"@

$envPath = ".env"
Set-Content -Path $envPath -Value $envContent

if (Test-Path $envPath) {
    Write-Host "✅ .env file created at: $(Get-Location)\$envPath" -ForegroundColor Green
} else {
    Write-Host "❌ Failed to create .env file" -ForegroundColor Red
}

Write-Host ""
Write-Host "════════════════════════════════════════════════════════════" -ForegroundColor Cyan

# Check .gitignore
Write-Host ""
Write-Host "🔒 Checking .gitignore..." -ForegroundColor Cyan

if (Test-Path ".gitignore") {
    $gitignoreContent = Get-Content ".gitignore" -Raw
    
    if ($gitignoreContent -match "\.env") {
        Write-Host "✅ .env is already in .gitignore" -ForegroundColor Green
    } else {
        Write-Host "⚠️  .env is NOT in .gitignore" -ForegroundColor Yellow
        Write-Host "   Adding .env to .gitignore..." -ForegroundColor Cyan
        Add-Content -Path ".gitignore" -Value "`n# Environment Variables`n.env`n*.env"
        Write-Host "✅ Added .env to .gitignore" -ForegroundColor Green
    }
} else {
    Write-Host "⚠️  .gitignore not found" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "════════════════════════════════════════════════════════════" -ForegroundColor Cyan

# Next Steps
Write-Host ""
Write-Host "🎯 Next Steps:" -ForegroundColor Green
Write-Host ""
Write-Host "  1️⃣  Restart VS Code completely (File → Exit)" -ForegroundColor Yellow
Write-Host "  2️⃣  Open new PowerShell/Terminal" -ForegroundColor Yellow
Write-Host "  3️⃣  Run: ./mvnw spring-boot:run" -ForegroundColor Yellow
Write-Host "  4️⃣  Check console for: ✅ Using OpenAI API Key from environment variable" -ForegroundColor Yellow
Write-Host "  5️⃣  Test AI Assistant at: http://localhost:8080/user/ai-assistance" -ForegroundColor Yellow
Write-Host ""

Write-Host "════════════════════════════════════════════════════════════" -ForegroundColor Cyan

# Verify Command
Write-Host ""
Write-Host "💡 To verify in new terminal, run:" -ForegroundColor Cyan
Write-Host "   echo `$env:OPENAI_API_KEY" -ForegroundColor White
Write-Host ""

Write-Host "✅ Setup Complete!" -ForegroundColor Green
Write-Host ""

# Pause to read output
Write-Host "Press any key to exit..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
