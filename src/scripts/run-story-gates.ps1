# Story dogrulama kapilari — tek giris noktasi.
# Kullanim:
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/run-story-gates.ps1 -StoryFile <path> -Gate create
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/run-story-gates.ps1 -StoryFile <path> -Gate dev-complete
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/run-story-gates.ps1 -StoryFile <path> -Gate review

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$StoryFile,

    [ValidateSet('create', 'dev-complete', 'review', 'done')]
    [string]$Gate = 'dev-complete'
)

$ErrorActionPreference = 'Stop'
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$validate = Join-Path $scriptDir 'validate-story.ps1'
$verify = Join-Path $scriptDir 'verify-story.ps1'
$shell = if (Get-Command pwsh -ErrorAction SilentlyContinue) { 'pwsh' } else { 'powershell' }

Write-Host "=== run-story-gates: $Gate ===" -ForegroundColor Cyan

& $shell -NoProfile -ExecutionPolicy Bypass -File $validate -StoryFile $StoryFile -Gate $Gate
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if ($Gate -in @('dev-complete', 'review', 'done')) {
    $verifyArgs = @('-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', $verify, '-StoryFile', $StoryFile)
    if ($Gate -ne 'create') {
        $verifyArgs += '-RequireSmokeEvidence'
    }
    & $shell @verifyArgs
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

Write-Host "=== run-story-gates: PASS ===" -ForegroundColor Green
exit 0
