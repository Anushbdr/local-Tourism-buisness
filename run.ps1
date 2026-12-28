param(
    [switch]$MySQL,
    [int]$Port = 8080,
    [switch]$NoBrowser
)

$ErrorActionPreference = "Stop"
$RootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $RootDir "backend"

Write-Host ""
Write-Host "=== Karnataka Trails - Smart Local Tourism Portal ===" -ForegroundColor Green

$env:PORT = "$Port"
$Url = "http://127.0.0.1:$Port"

if ($MySQL) {
    if (-not $env:DB_PASSWORD) {
        $SecurePwd = Read-Host "Enter MySQL root password" -AsSecureString
        $BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($SecurePwd)
        try { $env:DB_PASSWORD = [System.Runtime.InteropServices.Marshal]::PtrToStringBSTR($BSTR) }
        finally { [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($BSTR) }
    }
    if (-not $env:DB_USERNAME) { $env:DB_USERNAME = "root" }
    Write-Host "Mode: MySQL 8 ($($env:DB_USERNAME)@localhost:3306)" -ForegroundColor Cyan
    $SpringArgs = @("spring-boot:run")
} else {
    Write-Host "Mode: Local Dev (Embedded H2 - auto-seeded demo data)" -ForegroundColor Cyan
    # Existing dev databases already have the schema. Avoid duplicate H2 constraints on restart.
    if ((Test-Path -LiteralPath (Join-Path $BackendDir "data/tourismdb.mv.db")) -and -not $env:SPRING_JPA_HIBERNATE_DDL_AUTO -and -not $env:SPRING_DATASOURCE_URL) {
        $env:SPRING_JPA_HIBERNATE_DDL_AUTO = "none"
    }
    $SpringArgs = @("spring-boot:run", "-Dspring-boot.run.profiles=dev")
}

if (-not $NoBrowser) {
    Start-Job -ScriptBlock {
        param($TargetUrl)
        for ($i = 0; $i -lt 40; $i++) {
            try {
                $r = Invoke-WebRequest -Uri "$TargetUrl/api/destinations/featured" -UseBasicParsing -TimeoutSec 2
                if ($r.StatusCode -eq 200) {
                    Start-Process $TargetUrl
                    break
                }
            } catch {
                Start-Sleep -Seconds 1
            }
        }
    } -ArgumentList $Url | Out-Null
}

Write-Host "Starting server at $Url ..." -ForegroundColor Yellow
Write-Host "Press Ctrl+C to stop." -ForegroundColor DarkGray
Write-Host ""

Set-Location $BackendDir
& mvn @SpringArgs
exit $LASTEXITCODE
