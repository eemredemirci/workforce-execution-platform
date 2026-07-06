# Story dosyasi duzenlendiginde yapisal dogrulama uyarisi (fail-open).
# stdin: postToolUse JSON

$ErrorActionPreference = 'SilentlyContinue'
$raw = [Console]::In.ReadToEnd()
if ([string]::IsNullOrWhiteSpace($raw)) { exit 0 }

try {
    $input = $raw | ConvertFrom-Json
}
catch {
    exit 0
}

# Dosya yolunu bul
$path = $null
if ($input.PSObject.Properties['file_path']) { $path = $input.file_path }
elseif ($input.PSObject.Properties['path']) { $path = $input.path }
elseif ($input.tool_input) {
    if ($input.tool_input.path) { $path = $input.tool_input.path }
    elseif ($input.tool_input.file_path) { $path = $input.tool_input.file_path }
}

if (-not $path) { exit 0 }
$normalized = $path -replace '\\', '/'
if ($normalized -notmatch 'implementation-artifacts/.*\.md$') { exit 0 }

$repoRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$validate = Join-Path $repoRoot 'src/scripts/validate-story.ps1'
if (-not (Test-Path -LiteralPath $validate)) { exit 0 }

$storyFull = if ([System.IO.Path]::IsPathRooted($path)) { $path } else { Join-Path $repoRoot $path }

$out = & powershell -NoProfile -ExecutionPolicy Bypass -File $validate -StoryFile $storyFull -Gate dev-complete 2>&1 | Out-String
if ($LASTEXITCODE -eq 0) { exit 0 }

$msg = $out.Trim() -replace '"', "'"
if ($msg.Length -gt 1500) { $msg = $msg.Substring(0, 1500) + '...' }

@{
    additional_context = "STORY DOGRULAMA (validate-story.ps1): $msg — review/done isaretlemeden once duzelt."
} | ConvertTo-Json -Compress | Write-Output
exit 0
