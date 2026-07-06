# BMAD resolve_customization.py icin Windows uyumlu Python bulucu.
# Kullanim:
#   powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/resolve-bmad-customization.ps1 -Skill <skill-dir> [-Key workflow]

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$Skill,

    [string]$Key
)

$ErrorActionPreference = 'Stop'

function Find-RepoRoot {
    $current = $PSScriptRoot
    while ($true) {
        if (Test-Path (Join-Path $current 'src\Workforce.sln')) { return $current }
        $parent = Split-Path $current -Parent
        if ($parent -eq $current) { return $null }
        $current = $parent
    }
}

$repoRoot = Find-RepoRoot
if (-not $repoRoot) {
    Write-Error 'Repo kok bulunamadi (src/Workforce.sln).'
}

$script = Join-Path $repoRoot '_bmad\scripts\resolve_customization.py'
if (-not (Test-Path -LiteralPath $script)) {
    Write-Error "resolve_customization.py bulunamadi: $script"
}

$pythonArgs = @($script, '--skill', $Skill)
if ($Key) {
    $pythonArgs += @('--key', $Key)
}

# python3 cogu Windows'ta Store stub; once py -3 ve python dene
$candidates = @(
    @{ Name = 'py'; Args = @('-3') },
    @{ Name = 'python'; Args = @() },
    @{ Name = 'python3'; Args = @() }
)

foreach ($c in $candidates) {
    if (-not (Get-Command $c.Name -ErrorAction SilentlyContinue)) { continue }
    $allArgs = $c.Args + $pythonArgs
    & $c.Name @allArgs
    exit $LASTEXITCODE
}

Write-Error 'Python bulunamadi (python3, py -3, python denendi).'
exit 1
