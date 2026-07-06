# Yerel Aspire gelistirme yardimcisi - sabit container sozlesmesi (Workforce.AppHost/Program.cs).
# Kullanım:
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action Preflight
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action PrintConnection
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action PrintUrls
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action Status
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action CleanOrphans
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action Start

[CmdletBinding()]
param(
    [ValidateSet('PrintConnection', 'PrintUrls', 'Status', 'Preflight', 'CleanOrphans', 'Start', 'Stop')]
    [string]$Action = 'Status',

    [switch]$Force
)

$ErrorActionPreference = 'Stop'

# AppHost Program.cs ile aynı sözleşme
$script:DevPassword = 'workforce.1234'
$script:PostgresUser = 'postgres'
$script:Database = 'workforce'
$script:ExpectedContainers = @('workforce-postgres', 'workforce-redis', 'workforce-rabbitmq')
$script:IntendedPorts = @{
    'workforce-postgres' = 5433
    'workforce-redis'    = 6379
    'workforce-rabbitmq' = 5672
}
# AppHost DevPorts.cs + launchSettings ile ayni process portlari
$script:ProcessUrls = @{
    'workforce-api'    = 'http://localhost:5115'
    'workforce-web'    = 'http://localhost:5194'
    'aspire-dashboard' = 'http://localhost:15043'
}

function Find-RepoRoot {
    $current = $PSScriptRoot
    while ($true) {
        $sln = Join-Path $current 'src\Workforce.sln'
        if (Test-Path -LiteralPath $sln) { return $current }
        $parent = Split-Path -Parent $current
        if ($parent -eq $current) { return $null }
        $current = $parent
    }
}

function Get-DockerHostPort {
    param([string]$ContainerName, [int]$ContainerPort)

    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        return $null
    }

    $line = docker port $ContainerName $ContainerPort 2>$null | Select-Object -First 1
    if ($line -match ':(\d+)$') {
        return [int]$Matches[1]
    }
    return $null
}

function Get-WorkforceConnectionString {
    $port = Get-DockerHostPort -ContainerName 'workforce-postgres' -ContainerPort 5432
    if (-not $port) {
        $port = $script:IntendedPorts['workforce-postgres']
    }
    return "Host=127.0.0.1;Port=$port;Database=$script:Database;Username=$script:PostgresUser;Password=$script:DevPassword"
}

function Show-Status {
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        Write-Host 'Docker CLI bulunamadi.' -ForegroundColor Red
        return
    }

    Write-Host 'Beklenen container adlari:' ($script:ExpectedContainers -join ', ')
    Write-Host 'Sifre (tum servisler):' $script:DevPassword
    Write-Host ''

    foreach ($name in $script:ExpectedContainers) {
        $info = docker ps -a --filter "name=^/${name}$" --format "{{.Names}}|{{.Status}}|{{.Ports}}" 2>$null
        if ($info) {
            Write-Host "  [OK] $info" -ForegroundColor Green
        }
        else {
            Write-Host "  [YOK] $name - AppHost baslat: dotnet run --project src/Workforce.AppHost --launch-profile http" -ForegroundColor Yellow
        }
    }

    $orphans = @(docker ps -a --format '{{.Names}}' 2>$null | Where-Object {
        $_ -match '^postgres-[a-f0-9]{6,}$' -or $_ -match '^redis-[a-f0-9]{6,}$' -or $_ -match '^rabbitmq-[a-f0-9]{6,}$'
    })
    if ($orphans.Count -gt 0) {
        Write-Host ''
        Write-Host "Eski Aspire container artiklari ($($orphans.Count)): $($orphans -join ', ')" -ForegroundColor Yellow
        Write-Host 'Temizlemek icin: aspire-dev.ps1 -Action CleanOrphans'
    }

    Write-Host ''
    Write-Host 'ConnectionStrings__workforce:'
    Write-Host (Get-WorkforceConnectionString)
    Write-Host ''
    Write-Host 'Sabit process URL (AppHost http profili):'
    foreach ($entry in $script:ProcessUrls.GetEnumerator() | Sort-Object Name) {
        Write-Host "  $($entry.Key): $($entry.Value)"
    }
}

function Remove-OrphanContainers {
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        Write-Error 'Docker CLI bulunamadi.'
    }

    $orphans = @(docker ps -a --format '{{.Names}}' 2>$null | Where-Object {
        $_ -match '^postgres-[a-f0-9]{6,}$' -or $_ -match '^redis-[a-f0-9]{6,}$' -or $_ -match '^rabbitmq-[a-f0-9]{6,}$'
    })

    if ($orphans.Count -eq 0) {
        Write-Host 'Temizlenecek eski Aspire container yok.'
        return
    }

    foreach ($name in $orphans) {
        if (-not $Force) {
            Write-Host "Kaldiriliyor: $name"
        }
        docker rm -f $name 2>$null | Out-Null
    }
    Write-Host "$($orphans.Count) eski container kaldirildi."
}

function Start-AppHost {
    $root = Find-RepoRoot
    if (-not $root) { Write-Error 'Repo koku bulunamadi.' }

    $appHost = Join-Path $root 'src\Workforce.AppHost\Workforce.AppHost.csproj'
    if (-not (Test-Path -LiteralPath $appHost)) { Write-Error "AppHost bulunamadi: $appHost" }

    Write-Host 'AppHost baslatiliyor (http profil). Durdurmak icin Ctrl+C veya -Action Stop.'
    Push-Location -LiteralPath $root
    try {
        dotnet run --project $appHost --launch-profile http
    }
    finally {
        Pop-Location
    }
}

function Stop-WorkforceProcesses {
    $names = @('Workforce.AppHost', 'Workforce.Api', 'Workforce.Worker', 'Workforce.Web')
    foreach ($procName in $names) {
        Get-Process -Name $procName -ErrorAction SilentlyContinue | ForEach-Object {
            Write-Host "Durduruluyor: $($procName) (PID $($_.Id))"
            Stop-Process -Id $_.Id -Force -ErrorAction SilentlyContinue
        }
    }
}

function Show-Preflight {
    $apiBase = $script:ProcessUrls['workforce-api']
    $healthUrl = "$apiBase/health"
    $containersOk = 0

    if (Get-Command docker -ErrorAction SilentlyContinue) {
        foreach ($name in $script:ExpectedContainers) {
            $running = docker ps --filter "name=^/${name}$" --filter 'status=running' -q 2>$null
            if ($running) { $containersOk++ }
        }
    }

    $apiUp = $false
    try {
        $resp = Invoke-WebRequest -Uri $healthUrl -UseBasicParsing -TimeoutSec 3
        $apiUp = ($resp.StatusCode -eq 200)
    }
    catch {
        $apiUp = $false
    }

    $procSummary = @()
    foreach ($procName in @('Workforce.AppHost', 'Workforce.Api', 'Workforce.Worker', 'Workforce.Web')) {
        $count = @(Get-Process -Name $procName -ErrorAction SilentlyContinue).Count
        if ($count -gt 0) {
            $procSummary += "${procName}=${count}"
        }
    }

    $buildSafe = -not (Get-Process -Name 'Workforce.Api', 'Workforce.Web' -ErrorAction SilentlyContinue)
    $conn = Get-WorkforceConnectionString

    Write-Host '=== Workforce Preflight ==='
    Write-Host "Containers: $containersOk/$($script:ExpectedContainers.Count) calisiyor"
    Write-Host "API ($healthUrl): $(if ($apiUp) { 'UP' } else { 'DOWN' })"
    Write-Host "Processes: $(if ($procSummary.Count -gt 0) { $procSummary -join ', ' } else { '(yok)' })"
    Write-Host "Build guvenli: $(if ($buildSafe) { 'EVET' } else { 'HAYIR (DLL kilit riski - once Stop)' })"
    Write-Host "ConnectionStrings__workforce: $conn"
    Write-Host ''
    Write-Host 'Sabit URL (PrintUrls):'
    foreach ($entry in $script:ProcessUrls.GetEnumerator() | Sort-Object Name) {
        Write-Host "  $($entry.Key): $($entry.Value)"
    }
    Write-Host ''

    if ($apiUp) {
        if (-not $buildSafe) {
            Write-Host "Oneri: Smoke icin mevcut API kullan ($apiBase). Build icin: aspire-dev.ps1 -Action Stop ; dotnet build src/Workforce.sln ; sonra Start veya kullanicinin AppHost instance."
        }
        else {
            Write-Host "Oneri: Smoke/HTTP testleri $apiBase uzerinden - yeni dotnet run baslatma."
        }
    }
    elseif ($containersOk -eq $script:ExpectedContainers.Count) {
        Write-Host 'Oneri: Container hazir; AppHost baslat: aspire-dev.ps1 -Action Start'
    }
    else {
        Write-Host 'Oneri: Container eksik veya Docker kapali; Docker Desktop ac, sonra aspire-dev.ps1 -Action Start'
    }
}

switch ($Action) {
    'PrintConnection' {
        Write-Output (Get-WorkforceConnectionString)
    }
    'PrintUrls' {
        foreach ($entry in $script:ProcessUrls.GetEnumerator() | Sort-Object Name) {
            Write-Output "$($entry.Key)=$($entry.Value)"
        }
    }
    'Status' {
        Show-Status
    }
    'Preflight' {
        Show-Preflight
    }
    'CleanOrphans' {
        Remove-OrphanContainers
    }
    'Start' {
        Start-AppHost
    }
    'Stop' {
        Stop-WorkforceProcesses
    }
}
