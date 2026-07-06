# Story Verification tablosundaki KOMUTLARI çalıştırır; exit code / sayısal çıktıyı karşılaştırır.
#
# NE YAPAR:
#   - Story ## Verification içindeki | Komut | Beklenen | tablosunu okur
#   - Her satırı repo kökünde powershell/pwsh ile çalıştırır
#   - Beklenen: exit 0, 200, >= N gibi değerlerle karşılaştırır
#
# NE YAPMAZ (buna güvenmeyin):
#   - Kod review / mimari doğrulama yapmaz
#   - AppHost dashboard'u açmaz, browser smoke yapmaz
#   - Smoke Evidence'nin agent tarafından yazılıp yazılmadığını doğrulamaz (-RequireSmokeEvidence hariç)
#   - Manuel adımları (Expected: manual:...) çalıştırmaz — sadece uyarı verir
#   - Aynı sohbette sahte "bitti" demeyi engellemez; oturum ayrımı ayrı kural
#
# Kullanım: powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/verify-story.ps1 -StoryFile path/to/story.md

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$StoryFile,

    [string]$RepoRoot,

    [switch]$RequireSmokeEvidence
)
$ErrorActionPreference = 'Stop'

# pwsh yoksa Windows PowerShell kullan (PATH'te pwsh olmayan ortamlar)
$script:ShellExe = 'pwsh'
if (-not (Get-Command $script:ShellExe -ErrorAction SilentlyContinue)) {
    $script:ShellExe = 'powershell'
}

function Find-RepoRoot {
    param([string]$StartPath)

    $current = (Resolve-Path -LiteralPath $StartPath).Path
    if (-not (Test-Path -LiteralPath $current -PathType Container)) {
        $current = Split-Path -Parent $current
    }

    while ($true) {
        $sln = Join-Path $current 'src\Workforce.sln'
        if (Test-Path -LiteralPath $sln) {
            return $current
        }
        $parent = Split-Path -Parent $current
        if ($parent -eq $current) {
            return $null
        }
        $current = $parent
    }
}

function Get-VerificationSection {
    param([string]$Content)

    if ($Content -notmatch '(?ms)^##\s+Verification\s*$(.*?)(?=^##\s|\z)') {
        return $null
    }
    return $Matches[1]
}

function Get-VerificationRows {
    param([string]$SectionText)

    $rows = @()
    foreach ($line in ($SectionText -split "`r?`n")) {
        $trimmed = $line.Trim()
        if ($trimmed -notmatch '^\|(.+)\|$') {
            continue
        }

        $parts = $trimmed.Trim('|').Split('|') | ForEach-Object { $_.Trim() }
        if ($parts.Count -lt 2) {
            continue
        }

        $col0 = $parts[0]
        $col1 = $parts[1]

        # Başlık ve ayırıcı satırlarını atla
        if ($col0 -match '^-+$' -or $col1 -match '^-+$') {
            continue
        }
        if ($col0 -match '^(Komut|Command)$' -and $col1 -match '^(Beklenen|Expected)$') {
            continue
        }

        $command = $col0.Trim('`').Trim()
        $expected = $col1.Trim('`').Trim()
        if ([string]::IsNullOrWhiteSpace($command)) {
            continue
        }

        $rows += [pscustomobject]@{
            Command  = $command
            Expected = $expected
        }
    }

    return $rows
}

function Test-StepExpectation {
    param(
        [int]$ExitCode,
        [string]$Output,
        [string]$Expected
    )

    $expected = $Expected.Trim()

    if ($expected -match '(?i)^exit\s*(?:code\s*)?(-?\d+)$') {
        return $ExitCode -eq [int]$Matches[1]
    }

    if ($expected -match '^(-?\d+)$') {
        $num = [int]$Matches[1]
        if ($ExitCode -eq $num) {
            return $true
        }
        $out = ($Output | Out-String).Trim()
        if ($out -eq "$num") {
            return $true
        }
        return $false
    }

    if ($expected -match '^(>=|<=|>|<|==|!=)\s*(-?\d+)$') {
        $op = $Matches[1]
        $num = [int]$Matches[2]
        $value = $ExitCode
        $out = ($Output | Out-String).Trim()
        if ($out -match '^-?\d+$') {
            $value = [int]$out
        }
        switch ($op) {
            '>=' { return $value -ge $num }
            '<=' { return $value -le $num }
            '>'  { return $value -gt $num }
            '<'  { return $value -lt $num }
            '==' { return $value -eq $num }
            '!=' { return $value -ne $num }
        }
    }

  # Bilinmeyen beklenti: exit 0 varsay
    return $ExitCode -eq 0
}

# --- Ana akış ---

$storyPath = Resolve-Path -LiteralPath $StoryFile

if ($RequireSmokeEvidence) {
    $validateScript = Join-Path (Split-Path -Parent $MyInvocation.MyCommand.Path) 'validate-story.ps1'
    if (Test-Path -LiteralPath $validateScript) {
        & powershell -NoProfile -ExecutionPolicy Bypass -File $validateScript -StoryFile $storyPath.Path -Gate dev-complete
        if ($LASTEXITCODE -ne 0) {
            Write-Host "verify-story: Smoke Evidence / yapısal doğrulama basarisiz." -ForegroundColor Red
            exit 1
        }
    }
}

if (-not $RepoRoot) {
    $RepoRoot = Find-RepoRoot -StartPath $storyPath.Path
}
if (-not $RepoRoot) {
    Write-Error "Repo kökü bulunamadı (src/Workforce.sln yukarı aranır)."
}

$storyContent = Get-Content -LiteralPath $storyPath.Path -Raw -Encoding UTF8
$section = Get-VerificationSection -Content $storyContent
if ($null -eq $section) {
    Write-Host "HATA: Story dosyasında ## Verification bölümü yok." -ForegroundColor Red
    exit 2
}

$rows = @(Get-VerificationRows -SectionText $section)
if ($rows.Count -eq 0) {
    Write-Host "HATA: Verification bölümünde çalıştırılacak tablo satırı yok." -ForegroundColor Red
    exit 2
}

Write-Host "Repo: $RepoRoot"
Write-Host "Story: $($storyPath.Path)"
Write-Host "Shell: $script:ShellExe"
Write-Host "Adim sayisi: $($rows.Count)"
Write-Host ""

$allPassed = $true
$step = 0
$aspireDevScript = Join-Path (Split-Path -Parent $MyInvocation.MyCommand.Path) 'aspire-dev.ps1'
Push-Location -LiteralPath $RepoRoot

try {
foreach ($row in $rows) {
    $step++
    Write-Host "[$step/$($rows.Count)] $($row.Command)"
    Write-Host "  Beklenen: $($row.Expected)"

    if ($row.Expected -match '(?i)^manual:') {
        Write-Host "  SONUC: ATLANDI (manuel adim - agent Smoke Evidence veya kullanici testi ile kanitlamali)" -ForegroundColor Yellow
        Write-Host ""
        continue
    }

    # EF komutları: sabit dev connection (aspire-dev.ps1)
    if ($row.Command -match 'dotnet ef' -and -not $env:ConnectionStrings__workforce) {
        if (Test-Path -LiteralPath $aspireDevScript) {
            $conn = & powershell -NoProfile -ExecutionPolicy Bypass -File $aspireDevScript -Action PrintConnection 2>$null
            if ($conn) {
                $env:ConnectionStrings__workforce = $conn.Trim()
                Write-Host "  ConnectionStrings__workforce otomatik set edildi (aspire-dev.ps1)" -ForegroundColor DarkGray
            }
        }
    }

    $output = & $script:ShellExe -NoProfile -Command $row.Command 2>&1
    $exitCode = $LASTEXITCODE
    if ($null -eq $exitCode) {
        $exitCode = 0
    }

    $passed = Test-StepExpectation -ExitCode $exitCode -Output ($output | Out-String) -Expected $row.Expected
    if ($passed) {
        Write-Host "  SONUC: PASS (exit $exitCode)" -ForegroundColor Green
    }
    else {
        Write-Host "  SONUC: FAIL (exit $exitCode)" -ForegroundColor Red
        if ($output) {
            Write-Host "  Cikti:"
            $output | ForEach-Object { Write-Host "    $_" }
        }
        $allPassed = $false
    }
    Write-Host ""
}
}
finally {
    Pop-Location
}

if ($allPassed) {
    Write-Host "Tum adimlar gecti." -ForegroundColor Green
    exit 0
}

Write-Host "Bir veya daha fazla adim basarisiz." -ForegroundColor Red
exit 1
