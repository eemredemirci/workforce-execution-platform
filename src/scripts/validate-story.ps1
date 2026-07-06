# Story dosyası yapısal doğrulama (validate-create-story yerine).
# Komut çalıştırmaz; Verification şablonu, Test politikası, Smoke Evidence, Status uyumunu kontrol eder.
# Kullanım: powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/validate-story.ps1 -StoryFile path/to/story.md

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$StoryFile,

    [ValidateSet('create', 'dev-complete', 'review', 'done')]
    [string]$Gate = 'dev-complete'
)

$ErrorActionPreference = 'Stop'

function Get-StoryStatus {
    param([string]$Content)
    if ($Content -match '(?m)^Status:\s*(\S+)') {
        return $Matches[1].Trim().ToLowerInvariant()
    }
    return ''
}

function Test-SectionExists {
    param([string]$Content, [string]$Name)
    $pattern = '(?ms)^##\s+' + [regex]::Escape($Name) + '\s*(\r?\n|$)'
    return $Content -match $pattern
}

function Get-SmokeEvidenceBody {
    param([string]$Content)
    if ($Content -notmatch '(?ms)^###\s+Smoke Evidence\s*$(.*?)(?=^###\s|^##\s|\z)') {
        return $null
    }
    return $Matches[1].Trim()
}

$storyPath = Resolve-Path -LiteralPath $StoryFile
$content = Get-Content -LiteralPath $storyPath.Path -Raw -Encoding UTF8
$issues = [System.Collections.Generic.List[string]]::new()
$status = Get-StoryStatus -Content $content

# --- create gate: story yazımı tamamlandığında ---
if ($Gate -in @('create', 'dev-complete', 'review', 'done')) {
    if (-not (Test-SectionExists -Content $content -Name 'Verification')) {
        $issues.Add('## Verification bölümü yok.')
    }
    elseif ($content -notmatch '(?im)\*\*Test\s+politika[^:]*:\*\*\s*(yok|unit|integration|e2e)') {
        $issues.Add('Verification icinde **Test politikasi:** satiri eksik (yok | unit | integration | e2e).')
    }
    elseif ($content -match '(?ms)^##\s+Verification\s*$(.*?)(?=^##\s|\z)') {
        $vSection = $Matches[1]
        $hasTableRow = $false
        foreach ($line in ($vSection -split "`r?`n")) {
            if ($line -match '^\|\s*`[^`]+`\s*\|\s*[^|]+\|\s*$' -and $line -notmatch 'Komut\s*\|\s*Beklenen') {
                $hasTableRow = $true
                break
            }
        }
        if (-not $hasTableRow) {
            $issues.Add('Verification tablosunda en az bir Komut | Beklenen satırı olmalı.')
        }
    }

    if ($content -notmatch '(?im)^##\s+Local dev') {
        $issues.Add('## Local dev onkosullari bolumu onerilir (Docker Desktop, http profil, portlar).')
    }
}

# --- dev-complete / review / done: implementasyon kanıtı ---
if ($Gate -in @('dev-complete', 'review', 'done')) {
    $smoke = Get-SmokeEvidenceBody -Content $content
    if ($null -eq $smoke -or $smoke.Length -lt 40) {
        $issues.Add('Dev Agent Record / ### Smoke Evidence eksik veya cok kisa (gercek terminal ciktisi gerekli).')
    }
    elseif ($smoke -match '(?i)^_\(|ornek:|gercek terminal ciktisi') {
        $issues.Add('Smoke Evidence placeholder; gercek komut ciktisi yazilmali.')
    }
    elseif ($smoke -notmatch '(?i)(exit\s*[=:]?\s*[1-9]?0[^0-9]|StatusCode\s*[=:]\s*200|http://localhost|Login to the dashboard|Tum adimlar gecti)') {
        $issues.Add('Smoke Evidence gercek calistirma kaniti icermiyor (exit code, localhost URL veya dashboard logu).')
    }
}

# --- review / done: sprint durumu uyumu ---
if ($Gate -in @('review', 'done')) {
    if ($status -eq 'review' -or $status -eq 'done') {
        if ($null -eq (Get-SmokeEvidenceBody -Content $content) -or (Get-SmokeEvidenceBody -Content $content).Length -lt 40) {
            $issues.Add("Status '$status' iken Smoke Evidence zorunlu.")
        }
    }
}

# AC ölçülebilirlik (uyarı seviyesi — create gate'te bilgi)
if ($Gate -eq 'create') {
    $acMeasurable = $content -match '(?i)(exit\s*0|status\s*code|200|localhost|/health|/alive|\d+\s+proje)'
    if (-not $acMeasurable) {
        $issues.Add('AC Then ifadelerinde ölçülebilir kriter az (URL, exit code, sayı, endpoint).')
    }
}

# Çıktı
$warnings = @($issues | Where-Object { $_ -match 'onerilir' })
$errors = @($issues | Where-Object { $_ -notmatch 'onerilir' })

foreach ($w in $warnings) {
    Write-Host "UYARI: $w" -ForegroundColor Yellow
}
foreach ($e in $errors) {
    Write-Host "HATA: $e" -ForegroundColor Red
}

if ($errors.Count -gt 0) {
    Write-Host "validate-story: FAIL ($($errors.Count) hata, $($warnings.Count) uyari)" -ForegroundColor Red
    exit 1
}

Write-Host "validate-story: PASS ($($warnings.Count) uyari)" -ForegroundColor Green
exit 0
